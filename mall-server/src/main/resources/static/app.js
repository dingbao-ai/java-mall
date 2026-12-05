const state = {
  token: localStorage.getItem('jm_token') || '',
  member: JSON.parse(localStorage.getItem('jm_member') || 'null'),
  categories: [],
  products: [],
  selectedCategoryId: null,
  keyword: '',
  sort: 'default',
  cart: [],
  coupons: [],
  myCoupons: [],
  addresses: [],
  currentView: 'store',
  orderStatusFilter: 'ALL',
  adminTab: 'orders',
  checkoutContext: null,
  currentDetail: null,
  selectedSkuId: null,
  detailQty: 1,
};

const STATUS_LABELS = {
  PENDING_PAY: '待支付（已锁库存）',
  PAID: '已支付 · 待发货',
  SHIPPED: '已发货 · 运输中',
  RECEIVED: '已收货 · 交易完成',
  CLOSED: '已关闭 / 已退款',
};

function fmtMoney(cents) {
  const n = Number(cents || 0) / 100;
  return '¥' + n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function fmtYuanShort(cents) {
  const n = Number(cents || 0) / 100;
  return Number.isInteger(n) ? '¥' + n.toLocaleString('zh-CN') : fmtMoney(cents);
}

function showToast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => el.classList.remove('show'), 2800);
}

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (state.token) headers['Authorization'] = 'Bearer ' + state.token;
  const res = await fetch(path, { ...options, headers });
  const json = await res.json().catch(() => ({ code: res.status, message: '网络异常' }));
  if (!res.ok || json.code !== 0) {
    if (res.status === 401) {
      logoutLocal();
    }
    throw new Error(json.message || '请求失败');
  }
  return json.data;
}

function saveAuth(token, member) {
  state.token = token;
  state.member = member;
  localStorage.setItem('jm_token', token);
  localStorage.setItem('jm_member', JSON.stringify(member));
  updateAuthUi();
}

function logoutLocal() {
  state.token = '';
  state.member = null;
  state.cart = [];
  state.myCoupons = [];
  localStorage.removeItem('jm_token');
  localStorage.removeItem('jm_member');
  updateAuthUi();
  updateCartBadge();
}

function updateAuthUi() {
  const btn = document.getElementById('btn-auth');
  if (state.member) {
    const roleTag = state.member.role === 'ADMIN' ? ' [管理]' : '';
    btn.textContent = state.member.nickname + roleTag;
  } else {
    btn.textContent = '登录 / 体验';
  }
}

function updateCartBadge() {
  const count = state.cart.reduce((acc, it) => acc + it.qty, 0);
  document.getElementById('cart-badge').textContent = String(count);
}

function openModal(id) {
  document.getElementById(id).classList.remove('hidden');
}

function closeModal(id) {
  document.getElementById(id).classList.add('hidden');
}

// === View Navigation ===
function switchView(view) {
  state.currentView = view;
  ['store', 'orders', 'admin'].forEach(v => {
    document.getElementById('view-' + v).classList.toggle('hidden', v !== view);
    document.getElementById('btn-nav-' + v).classList.toggle('active', v === view);
  });
  if (view === 'orders') loadMyOrders();
  if (view === 'admin') loadAdminView();
}

// === Catalog ===
async function loadCategories() {
  state.categories = await api('/api/v1/categories');
  const wrap = document.getElementById('category-tabs');
  const tabs = [{ id: null, name: '全部新品' }, ...state.categories];
  wrap.innerHTML = tabs.map(c => `
    <button class="tab-chip ${state.selectedCategoryId === c.id ? 'active' : ''}" data-cat="${c.id ?? ''}">
      ${escapeHtml(c.name)}
    </button>
  `).join('');
  wrap.querySelectorAll('button').forEach(btn => {
    btn.addEventListener('click', () => {
      state.selectedCategoryId = btn.dataset.cat ? Number(btn.dataset.cat) : null;
      wrap.querySelectorAll('button').forEach(b => b.classList.toggle('active', b === btn));
      loadProducts();
    });
  });
}

async function loadProducts() {
  const qs = new URLSearchParams();
  if (state.selectedCategoryId) qs.set('categoryId', state.selectedCategoryId);
  if (state.keyword) qs.set('keyword', state.keyword);
  if (state.sort) qs.set('sort', state.sort);
  state.products = await api('/api/v1/products?' + qs.toString());
  const grid = document.getElementById('product-grid');
  if (!state.products.length) {
    grid.innerHTML = `<div class="order-card" style="grid-column:1/-1;text-align:center;color:var(--ink-secondary)">未找到匹配的 Apple 新品，请更换搜索词试试。</div>`;
    return;
  }
  grid.innerHTML = state.products.map(p => `
    <article class="product-card" data-spu="${p.id}">
      <div class="product-media">
        <img src="${p.coverImage}" alt="${escapeHtml(p.title)}" loading="lazy" />
        ${p.badge ? `<span class="product-badge">${escapeHtml(p.badge)}</span>` : ''}
      </div>
      <div class="product-body">
        <div class="product-cat">${escapeHtml(p.categoryName)} · ${p.skuCount} 款配置</div>
        <h3 class="product-title">${escapeHtml(p.title)}</h3>
        <p class="product-sub">${escapeHtml(p.subTitle)}</p>
        <div class="price-block">
          <div class="price-main">${fmtMoney(p.minPrice)} <span style="font-size:12px;font-weight:500;color:var(--ink-secondary)">起</span></div>
          <div class="price-compare">
            <span>苹果官网价 ${fmtYuanShort(p.officialMinPrice)} 起</span>
            <span class="markup-tag">+10%</span>
          </div>
        </div>
        <div class="card-footer-row">
          <span>已售 ${p.salesCount} · 现货 ${p.totalAvailableStock}</span>
          <span style="color:var(--accent);font-weight:600">选规格 &rarr;</span>
        </div>
      </div>
    </article>
  `).join('');
  grid.querySelectorAll('.product-card').forEach(card => {
    card.addEventListener('click', () => openProductDetail(Number(card.dataset.spu)));
  });
}

// === Coupons ===
async function loadCoupons() {
  state.coupons = await api('/api/v1/coupons/templates');
  if (state.token) {
    try { state.myCoupons = await api('/api/v1/coupons/mine'); } catch {}
  }
  const claimedIds = new Set(state.myCoupons.map(c => c.templateId));
  const wrap = document.getElementById('coupon-list');
  wrap.innerHTML = state.coupons.map(c => {
    const claimed = claimedIds.has(c.id);
    return `
      <div class="coupon-card">
        <div class="coupon-amount">${fmtYuanShort(c.discountAmount)}</div>
        <div class="coupon-meta">
          <div class="coupon-name">${escapeHtml(c.name)}</div>
          <div class="coupon-desc">满 ${fmtYuanShort(c.minThreshold)} 可用</div>
        </div>
        <button class="btn-sm ${claimed ? 'btn-secondary' : 'btn-primary'}" data-claim="${c.id}" ${claimed ? 'disabled' : ''}>
          ${claimed ? '已领取' : '领取'}
        </button>
      </div>
    `;
  }).join('');
  wrap.querySelectorAll('[data-claim]').forEach(btn => {
    btn.addEventListener('click', async () => {
      if (!state.token) { openAuthModal(); return; }
      try {
        await api('/api/v1/coupons/claim/' + btn.dataset.claim, { method: 'POST' });
        showToast('优惠券领取成功，结算时可选择使用');
        loadCoupons();
      } catch (e) { showToast(e.message); }
    });
  });
}

// === Product Detail & SKU Selection ===
async function openProductDetail(spuId) {
  try {
    const detail = await api('/api/v1/products/' + spuId);
    state.currentDetail = detail;
    state.selectedSkuId = detail.skus[0]?.id || null;
    state.detailQty = 1;
    renderProductDetail();
    openModal('modal-product');
  } catch (e) { showToast(e.message); }
}

function renderProductDetail() {
  const { spu, categoryName, skus } = state.currentDetail;
  const sku = skus.find(s => s.id === state.selectedSkuId) || skus[0];
  const tags = (spu.highlights || '').split('|').filter(Boolean);
  const body = document.getElementById('product-detail-body');
  body.innerHTML = `
    <div class="detail-grid">
      <div>
        <img class="detail-img" src="${sku?.imageUrl || spu.coverImage}" alt="${escapeHtml(spu.title)}" />
        <div class="highlight-tags">${tags.map(t => `<span>${escapeHtml(t)}</span>`).join('')}</div>
        <p style="font-size:13.5px;color:var(--ink-secondary);line-height:1.7;margin:10px 0 0">${escapeHtml(spu.description)}</p>
      </div>
      <div>
        <div style="font-size:12px;color:var(--ink-muted)">${escapeHtml(categoryName)} · 编码 ${escapeHtml(sku.skuCode)}</div>
        <h2 style="margin:4px 0 6px;font-size:24px;letter-spacing:-0.02em">${escapeHtml(spu.title)}</h2>
        <p style="margin:0 0 14px;font-size:14px;color:var(--ink-secondary)">${escapeHtml(spu.subTitle)}</p>

        <div class="box-panel">
          <div style="display:flex;align-items:baseline;gap:12px;flex-wrap:wrap">
            <span style="font-size:28px;font-weight:700;letter-spacing:-0.02em">${fmtMoney(sku.price)}</span>
            <span class="markup-tag">官网价 +10%</span>
          </div>
          <div style="font-size:13px;color:var(--ink-secondary);margin-top:4px">
            苹果中国官网参考价：<strong>${fmtYuanShort(sku.officialPrice)}</strong> · 实时可售库存：<strong>${sku.availableStock}</strong> 件（锁定 ${sku.lockedStock} 件）
          </div>
        </div>

        <div style="font-size:13px;font-weight:600;margin-bottom:8px">选择配置规格</div>
        <div class="sku-list">
          ${skus.map(s => `
            <button class="sku-option ${s.id === sku.id ? 'selected' : ''}" data-sku="${s.id}">
              <div>
                <div style="font-weight:600;font-size:14px">${escapeHtml(s.specLabel)}</div>
                <div style="font-size:11.5px;color:var(--ink-muted)">现货 ${s.availableStock} 件</div>
              </div>
              <div class="sku-opt-price">
                <strong>${fmtMoney(s.price)}</strong>
                <small>官网 ${fmtYuanShort(s.officialPrice)}</small>
              </div>
            </button>
          `).join('')}
        </div>

        <div class="qty-row">
          <span style="font-size:13.5px;font-weight:500">购买数量</span>
          <div class="stepper">
            <button id="btn-qty-minus">-</button>
            <span id="detail-qty-val">${state.detailQty}</span>
            <button id="btn-qty-plus">+</button>
          </div>
        </div>

        <div class="detail-actions">
          <button id="btn-add-cart" class="btn-secondary" ${sku.availableStock <= 0 ? 'disabled' : ''}>加入购物袋</button>
          <button id="btn-buy-now" class="btn-primary" ${sku.availableStock <= 0 ? 'disabled' : ''}>立即购买</button>
        </div>
      </div>
    </div>
  `;

  body.querySelectorAll('[data-sku]').forEach(btn => {
    btn.addEventListener('click', () => {
      state.selectedSkuId = Number(btn.dataset.sku);
      renderProductDetail();
    });
  });
  document.getElementById('btn-qty-minus').addEventListener('click', () => {
    state.detailQty = Math.max(1, state.detailQty - 1);
    document.getElementById('detail-qty-val').textContent = state.detailQty;
  });
  document.getElementById('btn-qty-plus').addEventListener('click', () => {
    state.detailQty = Math.min(20, state.detailQty + 1);
    document.getElementById('detail-qty-val').textContent = state.detailQty;
  });
  document.getElementById('btn-add-cart').addEventListener('click', async () => {
    if (!state.token) { closeModal('modal-product'); openAuthModal(); return; }
    try {
      state.cart = await api('/api/v1/cart/items', {
        method: 'POST',
        body: JSON.stringify({ skuId: sku.id, qty: state.detailQty })
      });
      updateCartBadge();
      showToast('已加入购物袋');
      closeModal('modal-product');
    } catch (e) { showToast(e.message); }
  });
  document.getElementById('btn-buy-now').addEventListener('click', async () => {
    if (!state.token) { closeModal('modal-product'); openAuthModal(); return; }
    closeModal('modal-product');
    openCheckout([{ skuId: sku.id, qty: state.detailQty }], false);
  });
}

// === Cart Drawer ===
async function loadCart() {
  if (!state.token) { state.cart = []; updateCartBadge(); return; }
  try {
    state.cart = await api('/api/v1/cart/items');
    updateCartBadge();
  } catch {}
}

function renderCartDrawer() {
  const body = document.getElementById('cart-items-body');
  if (!state.token) {
    body.innerHTML = `<div style="text-align:center;padding:40px 10px"><p style="color:var(--ink-secondary)">请先登录后查看购物袋</p><button class="btn-primary" id="btn-cart-login">立即登录 / 一键体验</button></div>`;
    document.getElementById('btn-cart-login').addEventListener('click', () => { closeModal('drawer-cart'); openAuthModal(); });
    document.getElementById('cart-total-display').textContent = '¥0.00';
    return;
  }
  if (!state.cart.length) {
    body.innerHTML = `<div style="text-align:center;padding:48px 10px;color:var(--ink-secondary)">购物袋还是空的，去挑选心仪的 Apple 新品吧。</div>`;
    document.getElementById('cart-total-display').textContent = '¥0.00';
    return;
  }
  const checkedTotal = state.cart.filter(i => i.checked).reduce((s, i) => s + i.subtotal, 0);
  document.getElementById('cart-total-display').textContent = fmtMoney(checkedTotal);
  body.innerHTML = state.cart.map(it => `
    <div class="cart-row">
      <input type="checkbox" ${it.checked ? 'checked' : ''} data-check="${it.skuId}" />
      <img src="${it.imageUrl}" alt="" />
      <div class="cart-info">
        <h4>${escapeHtml(it.spuTitle)}</h4>
        <p>${escapeHtml(it.specLabel)} · 官网 ${fmtYuanShort(it.officialPrice)}</p>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <strong>${fmtMoney(it.unitPrice)}</strong>
          <div class="stepper">
            <button data-cdec="${it.skuId}" data-qty="${it.qty}">-</button>
            <span>${it.qty}</span>
            <button data-cinc="${it.skuId}" data-qty="${it.qty}">+</button>
          </div>
        </div>
      </div>
    </div>
  `).join('');

  body.querySelectorAll('[data-check]').forEach(el => {
    el.addEventListener('change', async () => {
      state.cart = await api('/api/v1/cart/items/' + el.dataset.check, {
        method: 'PATCH', body: JSON.stringify({ checked: el.checked })
      });
      updateCartBadge();
      renderCartDrawer();
    });
  });
  body.querySelectorAll('[data-cdec]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const next = Number(btn.dataset.qty) - 1;
      state.cart = await api('/api/v1/cart/items/' + btn.dataset.cdec, {
        method: 'PATCH', body: JSON.stringify({ qty: next })
      });
      updateCartBadge();
      renderCartDrawer();
    });
  });
  body.querySelectorAll('[data-cinc]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const next = Number(btn.dataset.qty) + 1;
      state.cart = await api('/api/v1/cart/items/' + btn.dataset.cinc, {
        method: 'PATCH', body: JSON.stringify({ qty: next })
      });
      updateCartBadge();
      renderCartDrawer();
    });
  });
}

// === Checkout & Mock Cashier ===
async function openCheckout(directItems, fromCart, selectedCouponId = null) {
  try {
    const [addresses, myCoupons, preview] = await Promise.all([
      api('/api/v1/member/addresses'),
      api('/api/v1/coupons/mine'),
      api('/api/v1/orders/preview', {
        method: 'POST',
        body: JSON.stringify({ items: directItems, userCouponId: selectedCouponId })
      })
    ]);
    state.addresses = addresses;
    state.myCoupons = myCoupons;
    state.checkoutContext = {
      directItems,
      fromCart,
      addressId: addresses[0]?.id || null,
      userCouponId: selectedCouponId,
      preview
    };
    renderCheckout();
    openModal('modal-checkout');
  } catch (e) { showToast(e.message); }
}

function renderCheckout() {
  const ctx = state.checkoutContext;
  const p = ctx.preview;
  const usableCoupons = state.myCoupons.filter(c => c.status === 'UNUSED' && p.totalAmount >= c.minThreshold);
  const body = document.getElementById('checkout-body');
  body.innerHTML = `
    <h2 style="margin:0 0 16px">确认订单（后端零信任核价）</h2>
    <div class="box-panel">
      <div style="font-size:13px;font-weight:600;margin-bottom:8px">收货地址</div>
      <select id="checkout-addr-select" style="width:100%;padding:10px;border-radius:8px;border:1px solid var(--border)">
        ${state.addresses.map(a => `
          <option value="${a.id}" ${a.id === ctx.addressId ? 'selected' : ''}>
            ${escapeHtml(a.receiverName)} ${escapeHtml(a.receiverPhone)} — ${escapeHtml(a.province + a.city + a.district + ' ' + a.detailAddress)}
          </option>
        `).join('')}
      </select>
    </div>

    <div class="box-panel">
      <div style="font-size:13px;font-weight:600;margin-bottom:8px">选择优惠券（自动按 SKU 比例分摊到分）</div>
      <select id="checkout-coupon-select" style="width:100%;padding:10px;border-radius:8px;border:1px solid var(--border)">
        <option value="">不使用优惠券（当前可用 ${usableCoupons.length} 张）</option>
        ${usableCoupons.map(c => `
          <option value="${c.id}" ${c.id === ctx.userCouponId ? 'selected' : ''}>
            ${escapeHtml(c.name)}（满 ${fmtYuanShort(c.minThreshold)} 减 ${fmtYuanShort(c.discountAmount)}）
          </option>
        `).join('')}
      </select>
    </div>

    <div style="margin-bottom:16px">
      ${p.lines.map(l => `
        <div class="order-item-row">
          <img src="${l.imageUrl}" alt="" />
          <div style="flex:1">
            <div style="font-weight:600;font-size:14px">${escapeHtml(l.spuTitle)} · ${escapeHtml(l.specLabel)}</div>
            <div style="font-size:12px;color:var(--ink-secondary)">
              单价 ${fmtMoney(l.unitPrice)} × ${l.qty}（官网参考价 ${fmtYuanShort(l.officialPrice)}）
              ${l.discountAmount > 0 ? ` · <span style="color:var(--success)">券分摊 -${fmtMoney(l.discountAmount)}</span>` : ''}
            </div>
          </div>
          <div style="text-align:right">
            <strong>${fmtMoney(l.payAmount)}</strong>
          </div>
        </div>
      `).join('')}
    </div>

    <div class="box-panel" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px">
      <div style="font-size:13px;color:var(--ink-secondary)">
        商品总额 ${fmtMoney(p.totalAmount)} · 优惠 -${fmtMoney(p.discountAmount)} · 顺丰包邮 ¥0.00
      </div>
      <div style="font-size:22px;font-weight:700">实付：${fmtMoney(p.payAmount)}</div>
    </div>

    <button id="btn-submit-order" class="btn-primary full-width">提交订单并锁定库存</button>
  `;

  document.getElementById('checkout-addr-select').addEventListener('change', e => {
    ctx.addressId = Number(e.target.value);
  });
  document.getElementById('checkout-coupon-select').addEventListener('change', e => {
    const cid = e.target.value ? Number(e.target.value) : null;
    openCheckout(ctx.directItems, ctx.fromCart, cid);
  });
  document.getElementById('btn-submit-order').addEventListener('click', async () => {
    const btn = document.getElementById('btn-submit-order');
    btn.disabled = true;
    btn.textContent = '正在锁库建单...';
    try {
      const orderView = await api('/api/v1/orders', {
        method: 'POST',
        body: JSON.stringify({
          items: ctx.directItems,
          addressId: ctx.addressId,
          userCouponId: ctx.userCouponId,
          confirmToken: p.confirmToken,
          fromCart: ctx.fromCart,
          remark: ''
        })
      });
      closeModal('modal-checkout');
      await loadCart();
      await loadProducts();
      openCashier(orderView.order);
    } catch (e) {
      showToast(e.message);
      btn.disabled = false;
      btn.textContent = '提交订单并锁定库存';
    }
  });
}

function openCashier(order) {
  const body = document.getElementById('cashier-body');
  body.innerHTML = `
    <h3 style="margin:0 0 6px">模拟收银台（沙箱环境）</h3>
    <p style="margin:0 0 18px;font-size:13px;color:var(--ink-secondary)">订单号：${escapeHtml(order.orderNo)} · 库存已为您锁定 30 分钟</p>
    <div class="box-panel" style="text-align:center">
      <div style="font-size:12.5px;color:var(--ink-secondary)">应付总额</div>
      <div style="font-size:32px;font-weight:700;margin:4px 0">${fmtMoney(order.payAmount)}</div>
      <div style="font-size:12px;color:var(--ink-muted)">演示环境不会产生真实资金扣款</div>
    </div>
    <div style="display:grid;gap:10px">
      <button class="btn-primary full-width" data-pay="MOCK_ALIPAY">模拟支付宝付款成功</button>
      <button class="btn-secondary full-width" data-pay="MOCK_WECHAT">模拟微信支付付款成功</button>
    </div>
  `;
  body.querySelectorAll('[data-pay]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        await api('/api/v1/payments/mock-pay/' + order.orderNo, {
          method: 'POST',
          body: JSON.stringify({ channel: btn.dataset.pay })
        });
        showToast('支付成功！库存已实扣，等待运营发货');
        closeModal('modal-cashier');
        loadProducts();
        switchView('orders');
      } catch (e) { showToast(e.message); }
    });
  });
  openModal('modal-cashier');
}

// === My Orders ===
async function loadMyOrders() {
  const wrap = document.getElementById('orders-container');
  if (!state.token) {
    wrap.innerHTML = `<div class="order-card" style="text-align:center"><p>请先登录后查看订单</p><button class="btn-primary" id="btn-ord-login">立即登录</button></div>`;
    document.getElementById('btn-ord-login').addEventListener('click', openAuthModal);
    return;
  }
  const list = await api('/api/v1/orders?status=' + state.orderStatusFilter);
  if (!list.length) {
    wrap.innerHTML = `<div class="order-card" style="text-align:center;color:var(--ink-secondary)">暂无订单记录。</div>`;
    return;
  }
  wrap.innerHTML = list.map(v => {
    const o = v.order;
    const canRefund = ['PAID', 'SHIPPED', 'RECEIVED'].includes(o.orderStatus);
    return `
      <div class="order-card">
        <div class="order-head">
          <div>
            <strong>${escapeHtml(o.orderNo)}</strong>
            <span style="margin-left:12px">${new Date(o.createdAt).toLocaleString('zh-CN')}</span>
            ${o.expressNo ? `<span style="margin-left:12px;color:var(--accent)">${escapeHtml(o.expressCompany)} ${escapeHtml(o.expressNo)}</span>` : ''}
          </div>
          <span class="status-pill status-${o.orderStatus}">${STATUS_LABELS[o.orderStatus] || o.orderStatus}</span>
        </div>
        <div style="font-size:12.5px;color:var(--ink-secondary);padding-top:10px">收货信息：${escapeHtml(o.receiverSnapshot)}</div>
        ${v.items.map(it => `
          <div class="order-item-row">
            <img src="${it.imageUrl}" alt="" />
            <div style="flex:1">
              <div style="font-weight:600;font-size:14px">${escapeHtml(it.spuTitle)} · ${escapeHtml(it.specLabel)}</div>
              <div style="font-size:12px;color:var(--ink-secondary)">
                单价 ${fmtMoney(it.unitPrice)} × ${it.qty} · 券分摊 -${fmtMoney(it.discountAmount)} · 实付 ${fmtMoney(it.payAmount)}
              </div>
            </div>
            <div>
              ${it.afterSaleStatus === 'REFUNDED' ? `<span class="status-pill">已退款 ${fmtMoney(it.refundedAmount)}</span>` :
                it.afterSaleStatus === 'PENDING' ? `<span class="status-pill status-PENDING_PAY">售后审核中</span>` :
                canRefund ? `<button class="btn-outline btn-sm" data-refund-item="${it.id}">申请售后退款</button>` : ''}
            </div>
          </div>
        `).join('')}
        <div class="order-foot">
          <div>总额 ${fmtMoney(o.totalAmount)} · 优惠 -${fmtMoney(o.discountAmount)} · <strong>实付 ${fmtMoney(o.payAmount)}</strong></div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            ${o.orderStatus === 'PENDING_PAY' ? `<button class="btn-primary btn-sm" data-pay-order="${o.orderNo}">去支付</button><button class="btn-danger btn-sm" data-cancel-order="${o.orderNo}">取消订单</button>` : ''}
            ${o.orderStatus === 'SHIPPED' ? `<button class="btn-primary btn-sm" data-recv-order="${o.orderNo}">确认收货</button>` : ''}
            <button class="btn-secondary btn-sm" data-buy-again="${o.orderNo}">再次购买</button>
          </div>
        </div>
      </div>
    `;
  }).join('');

  wrap.querySelectorAll('[data-pay-order]').forEach(btn => {
    btn.addEventListener('click', () => {
      const found = list.find(x => x.order.orderNo === btn.dataset.payOrder);
      if (found) openCashier(found.order);
    });
  });
  wrap.querySelectorAll('[data-cancel-order]').forEach(btn => {
    btn.addEventListener('click', async () => {
      await api('/api/v1/orders/' + btn.dataset.cancelOrder + '/cancel', { method: 'POST' });
      showToast('订单已取消，锁定库存与优惠券已释放');
      loadMyOrders();
      loadProducts();
    });
  });
  wrap.querySelectorAll('[data-recv-order]').forEach(btn => {
    btn.addEventListener('click', async () => {
      await api('/api/v1/orders/' + btn.dataset.recvOrder + '/confirm-receive', { method: 'POST' });
      showToast('已确认收货');
      loadMyOrders();
    });
  });
  wrap.querySelectorAll('[data-buy-again]').forEach(btn => {
    btn.addEventListener('click', async () => {
      await api('/api/v1/orders/' + btn.dataset.buyAgain + '/buy-again', { method: 'POST' });
      await loadCart();
      showToast('已将订单商品重新加入购物袋');
      renderCartDrawer();
      openModal('drawer-cart');
    });
  });
  wrap.querySelectorAll('[data-refund-item]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        await api('/api/v1/after-sales', {
          method: 'POST',
          body: JSON.stringify({ orderItemId: Number(btn.dataset.refundItem), type: 'REFUND_ONLY', reason: '演示测试：按实付分摊金额申请退款' })
        });
        showToast('售后申请已提交，可在运营后台审批');
        loadMyOrders();
      } catch (e) { showToast(e.message); }
    });
  });
}

// === Admin View ===
async function loadAdminView() {
  const kpi = document.getElementById('admin-kpi-grid');
  const panel = document.getElementById('admin-panel-content');
  if (!state.member || state.member.role !== 'ADMIN') {
    kpi.innerHTML = '';
    panel.innerHTML = `<div class="order-card" style="text-align:center"><p>运营后台需要管理员权限，点击右上角「一键切换管理员账号」即可体验发货、售后审批与库存定价管理。</p></div>`;
    return;
  }
  const stats = await api('/admin-api/v1/dashboard');
  kpi.innerHTML = `
    <div class="kpi-card"><div class="kpi-label">累计实付 GMV</div><div class="kpi-value">${fmtMoney(stats.gmvCents)}</div></div>
    <div class="kpi-card"><div class="kpi-label">总订单数</div><div class="kpi-value">${stats.totalOrders}</div></div>
    <div class="kpi-card"><div class="kpi-label">待发货订单</div><div class="kpi-value" style="color:var(--accent)">${stats.toShipCount}</div></div>
    <div class="kpi-card"><div class="kpi-label">待处理售后</div><div class="kpi-value" style="color:var(--danger)">${stats.pendingRefundCount}</div></div>
  `;

  if (state.adminTab === 'orders') {
    const orders = await api('/admin-api/v1/orders');
    panel.innerHTML = `
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>订单号</th><th>状态</th><th>实付金额</th><th>收货信息</th><th>物流</th><th>操作</th></tr></thead>
          <tbody>
            ${orders.map(v => `
              <tr>
                <td><strong>${escapeHtml(v.order.orderNo)}</strong></td>
                <td><span class="status-pill status-${v.order.orderStatus}">${STATUS_LABELS[v.order.orderStatus] || v.order.orderStatus}</span></td>
                <td>${fmtMoney(v.order.payAmount)}</td>
                <td>${escapeHtml(v.order.receiverSnapshot)}</td>
                <td>${v.order.expressNo ? escapeHtml(v.order.expressCompany + ' ' + v.order.expressNo) : '-'}</td>
                <td>
                  ${v.order.orderStatus === 'PAID' ? `<button class="btn-primary btn-sm" data-ship="${v.order.orderNo}">顺丰一键发货</button>` : '-'}
                </td>
              </tr>
            `).join('') || '<tr><td colspan="6" style="text-align:center;color:var(--ink-secondary)">暂无订单</td></tr>'}
          </tbody>
        </table>
      </div>
    `;
    panel.querySelectorAll('[data-ship]').forEach(btn => {
      btn.addEventListener('click', async () => {
        await api('/admin-api/v1/orders/' + btn.dataset.ship + '/ship', {
          method: 'POST',
          body: JSON.stringify({ expressCompany: '顺丰速运特快' })
        });
        showToast('发货成功，运单号已回填');
        loadAdminView();
      });
    });
  } else if (state.adminTab === 'aftersales') {
    const list = await api('/admin-api/v1/after-sales');
    panel.innerHTML = `
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>售后单号</th><th>原订单号</th><th>申请退款额（分摊后）</th><th>原因</th><th>状态</th><th>审批</th></tr></thead>
          <tbody>
            ${list.map(a => `
              <tr>
                <td><strong>${escapeHtml(a.afterSaleNo)}</strong></td>
                <td>${escapeHtml(a.orderNo)}</td>
                <td><strong>${fmtMoney(a.applyAmount)}</strong></td>
                <td>${escapeHtml(a.reason)}</td>
                <td><span class="status-pill">${a.status}</span></td>
                <td>
                  ${a.status === 'PENDING' ? `
                    <button class="btn-primary btn-sm" data-as-ok="${a.id}">同意退款并回滚库存</button>
                    <button class="btn-danger btn-sm" data-as-no="${a.id}">驳回</button>
                  ` : '-'}
                </td>
              </tr>
            `).join('') || '<tr><td colspan="6" style="text-align:center;color:var(--ink-secondary)">暂无售后申请</td></tr>'}
          </tbody>
        </table>
      </div>
    `;
    panel.querySelectorAll('[data-as-ok]').forEach(b => b.addEventListener('click', async () => {
      await api('/admin-api/v1/after-sales/' + b.dataset.asOk + '/handle', { method: 'POST', body: JSON.stringify({ approve: true }) });
      showToast('已同意退款并恢复库存');
      loadAdminView();
      loadProducts();
    }));
    panel.querySelectorAll('[data-as-no]').forEach(b => b.addEventListener('click', async () => {
      await api('/admin-api/v1/after-sales/' + b.dataset.asNo + '/handle', { method: 'POST', body: JSON.stringify({ approve: false }) });
      showToast('已驳回售后申请');
      loadAdminView();
    }));
  } else {
    const skus = await api('/admin-api/v1/skus');
    panel.innerHTML = `
      <div class="box-panel" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px">
        <div>
          <strong>全店官网加价率批量调整</strong>
          <div style="font-size:12.5px;color:var(--ink-secondary)">当前全部 ${skus.length} 个 Apple SKU 默认按苹果中国官网价 +10% 定价，可一键重新计算全店售价</div>
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          <input id="markup-pct-input" type="number" value="10" style="width:80px;padding:7px 10px;border-radius:8px;border:1px solid var(--border)" />
          <span>%</span>
          <button id="btn-apply-markup" class="btn-primary btn-sm">一键应用全店</button>
        </div>
      </div>
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>SKU 编码</th><th>商品</th><th>规格</th><th>官网价</th><th>本店售价</th><th>总库存 / 锁定 / 可售</th><th>补货</th></tr></thead>
          <tbody>
            ${skus.map(s => `
              <tr>
                <td><code>${escapeHtml(s.skuCode)}</code></td>
                <td>${escapeHtml(s.spuTitle)}</td>
                <td>${escapeHtml(s.specLabel)}</td>
                <td>${fmtYuanShort(s.officialPrice)}</td>
                <td><strong>${fmtMoney(s.price)}</strong></td>
                <td>${s.totalStock} / ${s.lockedStock} / <strong>${s.availableStock}</strong></td>
                <td><button class="btn-outline btn-sm" data-restock="${s.skuId}" data-cur="${s.totalStock}">+20 补货</button></td>
              </tr>
            `).join('')}
          </tbody>
        </table>
      </div>
    `;
    document.getElementById('btn-apply-markup').addEventListener('click', async () => {
      const pct = Number(document.getElementById('markup-pct-input').value);
      const res = await api('/admin-api/v1/pricing/apply-markup', { method: 'POST', body: JSON.stringify({ markupPercent: pct }) });
      showToast(`已按官网价 ${pct >= 0 ? '+' : ''}${pct}% 重算全部 ${res.updatedSkuCount} 个 SKU 售价`);
      loadAdminView();
      loadProducts();
    });
    panel.querySelectorAll('[data-restock]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const nextTotal = Number(btn.dataset.cur) + 20;
        await api('/admin-api/v1/skus/' + btn.dataset.restock, { method: 'PATCH', body: JSON.stringify({ totalStock: nextTotal }) });
        showToast('库存已补货 +20');
        loadAdminView();
        loadProducts();
      });
    });
  }
}

// === Auth Modal ===
function openAuthModal() {
  const body = document.getElementById('auth-body');
  if (state.member) {
    body.innerHTML = `
      <h3 style="margin:0 0 12px">当前账号</h3>
      <div class="box-panel">
        <div><strong>${escapeHtml(state.member.nickname)}</strong>（${escapeHtml(state.member.username)}）</div>
        <div style="font-size:12.5px;color:var(--ink-secondary);margin-top:4px">角色：${state.member.role}</div>
      </div>
      <div style="display:grid;gap:10px">
        <button id="btn-switch-buyer" class="btn-secondary">切换为演示买家（demo）</button>
        <button id="btn-switch-admin" class="btn-secondary">切换为演示管理员（admin）</button>
        <button id="btn-do-logout" class="btn-danger">退出登录</button>
      </div>
    `;
    document.getElementById('btn-switch-buyer').addEventListener('click', () => quickLogin('demo', 'Demo@2026'));
    document.getElementById('btn-switch-admin').addEventListener('click', () => quickLogin('admin', 'Admin@2026'));
    document.getElementById('btn-do-logout').addEventListener('click', async () => {
      try { await api('/api/v1/auth/logout', { method: 'POST' }); } catch {}
      logoutLocal();
      closeModal('modal-auth');
      showToast('已退出登录');
    });
  } else {
    body.innerHTML = `
      <h3 style="margin:0 0 6px">登录或注册 Java Mall</h3>
      <p style="margin:0 0 16px;font-size:13px;color:var(--ink-secondary)">可直接一键使用体验账号，或注册新账号</p>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:18px">
        <button id="btn-q-buyer" class="btn-secondary btn-sm">一键买家体验</button>
        <button id="btn-q-admin" class="btn-secondary btn-sm">一键管理员体验</button>
      </div>
      <div class="form-group"><label>用户名</label><input id="auth-user" placeholder="如 demo 或新用户名" /></div>
      <div class="form-group"><label>密码</label><input id="auth-pass" type="password" placeholder="至少 6 位" /></div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:16px">
        <button id="btn-login-submit" class="btn-primary">登录</button>
        <button id="btn-reg-submit" class="btn-outline">注册新账号</button>
      </div>
    `;
    document.getElementById('btn-q-buyer').addEventListener('click', () => quickLogin('demo', 'Demo@2026'));
    document.getElementById('btn-q-admin').addEventListener('click', () => quickLogin('admin', 'Admin@2026'));
    document.getElementById('btn-login-submit').addEventListener('click', async () => {
      try {
        const res = await api('/api/v1/auth/login', {
          method: 'POST',
          body: JSON.stringify({ username: document.getElementById('auth-user').value, password: document.getElementById('auth-pass').value })
        });
        saveAuth(res.token, res.member);
        closeModal('modal-auth');
        await Promise.all([loadCart(), loadCoupons()]);
        showToast('欢迎回来，' + res.member.nickname);
      } catch (e) { showToast(e.message); }
    });
    document.getElementById('btn-reg-submit').addEventListener('click', async () => {
      try {
        const u = document.getElementById('auth-user').value;
        const p = document.getElementById('auth-pass').value;
        const res = await api('/api/v1/auth/register', {
          method: 'POST',
          body: JSON.stringify({ username: u, password: p, nickname: u })
        });
        saveAuth(res.token, res.member);
        closeModal('modal-auth');
        await Promise.all([loadCart(), loadCoupons()]);
        showToast('注册成功，已自动登录');
      } catch (e) { showToast(e.message); }
    });
  }
  openModal('modal-auth');
}

async function quickLogin(username, password) {
  try {
    const res = await api('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    });
    saveAuth(res.token, res.member);
    closeModal('modal-auth');
    await Promise.all([loadCart(), loadCoupons()]);
    showToast('已登录为 ' + res.member.nickname);
    if (state.currentView === 'admin') loadAdminView();
    if (state.currentView === 'orders') loadMyOrders();
  } catch (e) { showToast(e.message); }
}

function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, m => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m]));
}

// === Bootstrap ===
document.addEventListener('DOMContentLoaded', async () => {
  updateAuthUi();

  document.querySelectorAll('[data-close]').forEach(el => {
    el.addEventListener('click', () => closeModal(el.dataset.close));
  });
  document.getElementById('nav-brand').addEventListener('click', e => { e.preventDefault(); switchView('store'); });
  document.getElementById('btn-nav-store').addEventListener('click', () => switchView('store'));
  document.getElementById('btn-nav-orders').addEventListener('click', () => switchView('orders'));
  document.getElementById('btn-nav-admin').addEventListener('click', () => switchView('admin'));
  document.getElementById('btn-auth').addEventListener('click', openAuthModal);
  document.getElementById('btn-open-cart').addEventListener('click', async () => {
    await loadCart();
    renderCartDrawer();
    openModal('drawer-cart');
  });
  document.getElementById('btn-go-checkout').addEventListener('click', () => {
    if (!state.token) { closeModal('drawer-cart'); openAuthModal(); return; }
    if (!state.cart.some(i => i.checked)) { showToast('请至少勾选一件商品'); return; }
    closeModal('drawer-cart');
    openCheckout(null, true);
  });
  document.getElementById('btn-hero-duo').addEventListener('click', () => openProductDetail(101));
  document.getElementById('btn-hero-demo-login').addEventListener('click', () => quickLogin('demo', 'Demo@2026'));
  document.getElementById('btn-admin-quick-login').addEventListener('click', () => quickLogin('admin', 'Admin@2026'));

  let searchTimer;
  document.getElementById('search-input').addEventListener('input', e => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
      state.keyword = e.target.value.trim();
      if (state.currentView !== 'store') switchView('store');
      loadProducts();
    }, 260);
  });
  document.getElementById('sort-select').addEventListener('change', e => {
    state.sort = e.target.value;
    loadProducts();
  });

  document.getElementById('order-status-tabs').querySelectorAll('button').forEach(btn => {
    btn.addEventListener('click', () => {
      state.orderStatusFilter = btn.dataset.status;
      document.getElementById('order-status-tabs').querySelectorAll('button').forEach(b => b.classList.toggle('active', b === btn));
      loadMyOrders();
    });
  });

  document.getElementById('admin-subtabs').querySelectorAll('button').forEach(btn => {
    btn.addEventListener('click', () => {
      state.adminTab = btn.dataset.tab;
      document.getElementById('admin-subtabs').querySelectorAll('button').forEach(b => b.classList.toggle('active', b === btn));
      loadAdminView();
    });
  });

  await Promise.all([loadCategories(), loadProducts(), loadCoupons(), loadCart()]);
});
