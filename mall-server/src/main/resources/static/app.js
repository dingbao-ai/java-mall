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

const t = (key, vars) => window.I18N.t(key, vars);

function statusLabel(status) {
  return t('status_' + status) || status;
}

function fmtMoney(cents) {
  const n = Number(cents || 0) / 100;
  return '¥' + n.toLocaleString(window.I18N.getLocale(), { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function fmtYuanShort(cents) {
  const n = Number(cents || 0) / 100;
  return Number.isInteger(n) ? '¥' + n.toLocaleString(window.I18N.getLocale()) : fmtMoney(cents);
}

function showToast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => el.classList.remove('show'), 2800);
}

function applyStaticI18n() {
  document.documentElement.lang = window.I18N.getLang();
  document.title = t('pageTitle');
  document.querySelectorAll('[data-i18n]').forEach(el => {
    el.textContent = t(el.dataset.i18n);
  });
  document.querySelectorAll('[data-i18n-html]').forEach(el => {
    el.innerHTML = t(el.dataset.i18nHtml);
  });
  document.querySelectorAll('[data-i18n-placeholder]').forEach(el => {
    el.placeholder = t(el.dataset.i18nPlaceholder);
  });
  updateAuthUi();
}

function initLanguageSwitcher() {
  const sel = document.getElementById('lang-select');
  sel.innerHTML = window.I18N.LANGS.map(l => `<option value="${l.code}">${l.label}</option>`).join('');
  sel.value = window.I18N.getLang();
  sel.addEventListener('change', () => {
    window.I18N.setLang(sel.value);
    applyStaticI18n();
    renderCategories();
    renderProducts();
    renderCoupons();
    if (!document.getElementById('drawer-cart').classList.contains('hidden')) renderCartDrawer();
    if (!document.getElementById('modal-product').classList.contains('hidden') && state.currentDetail) renderProductDetail();
    if (!document.getElementById('modal-checkout').classList.contains('hidden') && state.checkoutContext) renderCheckout();
    if (state.currentView === 'orders') loadMyOrders();
    if (state.currentView === 'admin') loadAdminView();
  });
}

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (state.token) headers['Authorization'] = 'Bearer ' + state.token;
  const res = await fetch(path, { ...options, headers });
  const json = await res.json().catch(() => ({ code: res.status, message: t('networkErr') }));
  if (!res.ok || json.code !== 0) {
    if (res.status === 401) {
      logoutLocal();
    }
    throw new Error(json.message || t('reqFailed'));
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
    const roleTag = state.member.role === 'ADMIN' ? t('adminTag') : '';
    btn.textContent = state.member.nickname + roleTag;
  } else {
    btn.textContent = t('authLoginBtn');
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
  renderCategories();
}

function renderCategories() {
  const wrap = document.getElementById('category-tabs');
  const tabs = [
    { id: null, name: t('allProducts') },
    ...state.categories.map(c => ({ ...c, name: window.I18N.locCategory(c.id, c.name) }))
  ];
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
  renderProducts();
}

function renderProducts() {
  const grid = document.getElementById('product-grid');
  if (!state.products.length) {
    grid.innerHTML = `<div class="order-card" style="grid-column:1/-1;text-align:center;color:var(--ink-secondary)">${escapeHtml(t('noProducts'))}</div>`;
    return;
  }
  const isEn = window.I18N.getLang() === 'en';
  grid.innerHTML = state.products.map(raw => {
    const p = window.I18N.locProduct(raw);
    const priceMainHtml = isEn
      ? `<span style="font-size:12px;font-weight:500;color:var(--ink-secondary)">${escapeHtml(t('fromSuffix'))}</span> ${fmtMoney(p.minPrice)}`
      : `${fmtMoney(p.minPrice)} <span style="font-size:12px;font-weight:500;color:var(--ink-secondary)">${escapeHtml(t('fromSuffix'))}</span>`;
    return `
      <article class="product-card" data-spu="${p.id}">
        <div class="product-media">
          <img src="${p.coverImage}" alt="${escapeHtml(p.title)}" loading="lazy" />
          ${p.badge ? `<span class="product-badge">${escapeHtml(p.badge)}</span>` : ''}
        </div>
        <div class="product-body">
          <div class="product-cat">${escapeHtml(p.categoryName)} · ${escapeHtml(t('skuConfigs', { n: p.skuCount }))}</div>
          <h3 class="product-title">${escapeHtml(p.title)}</h3>
          <p class="product-sub">${escapeHtml(p.subTitle)}</p>
          <div class="price-block">
            <div class="price-main">${priceMainHtml}</div>
            <div class="price-compare">
              <span>${escapeHtml(t('officialPriceShort', { price: fmtYuanShort(p.officialMinPrice) }))}</span>
              <span class="markup-tag">+10%</span>
            </div>
          </div>
          <div class="card-footer-row">
            <span>${escapeHtml(t('soldAndStock', { sales: p.salesCount, stock: p.totalAvailableStock }))}</span>
            <span style="color:var(--accent);font-weight:600">${escapeHtml(t('chooseSpec'))}</span>
          </div>
        </div>
      </article>
    `;
  }).join('');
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
  renderCoupons();
}

function renderCoupons() {
  const claimedIds = new Set(state.myCoupons.map(c => c.templateId));
  const wrap = document.getElementById('coupon-list');
  wrap.innerHTML = state.coupons.map(raw => {
    const c = window.I18N.locCoupon(raw);
    const claimed = claimedIds.has(c.id);
    return `
      <div class="coupon-card">
        <div class="coupon-amount">${fmtYuanShort(c.discountAmount)}</div>
        <div class="coupon-meta">
          <div class="coupon-name">${escapeHtml(c.name)}</div>
          <div class="coupon-desc">${escapeHtml(t('couponThreshold', { amount: fmtYuanShort(c.minThreshold) }))}</div>
        </div>
        <button class="btn-sm ${claimed ? 'btn-secondary' : 'btn-primary'}" data-claim="${c.id}" ${claimed ? 'disabled' : ''}>
          ${escapeHtml(claimed ? t('couponClaimed') : t('couponClaim'))}
        </button>
      </div>
    `;
  }).join('');
  wrap.querySelectorAll('[data-claim]').forEach(btn => {
    btn.addEventListener('click', async () => {
      if (!state.token) { openAuthModal(); return; }
      try {
        await api('/api/v1/coupons/claim/' + btn.dataset.claim, { method: 'POST' });
        showToast(t('couponClaimOk'));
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
  const rawSpu = state.currentDetail.spu;
  const spu = window.I18N.locProduct({ ...rawSpu, categoryName: state.currentDetail.categoryName });
  const skus = state.currentDetail.skus;
  const sku = skus.find(s => s.id === state.selectedSkuId) || skus[0];
  const tags = (spu.highlights || '').split('|').filter(Boolean);
  const body = document.getElementById('product-detail-body');
  body.innerHTML = `
    <div class="detail-grid">
      <div>
        <img class="detail-img" src="${sku?.imageUrl || spu.coverImage}" alt="${escapeHtml(spu.title)}" style="background:#fff" />
        <div class="highlight-tags">${tags.map(tg => `<span>${escapeHtml(tg)}</span>`).join('')}</div>
        <p style="font-size:13.5px;color:var(--ink-secondary);line-height:1.7;margin:10px 0 0">${escapeHtml(spu.description)}</p>
      </div>
      <div>
        <div style="font-size:12px;color:var(--ink-muted)">${escapeHtml(spu.categoryName)} · ${escapeHtml(t('skuCodeLabel'))} ${escapeHtml(sku.skuCode)}</div>
        <h2 style="margin:4px 0 6px;font-size:24px;letter-spacing:-0.02em">${escapeHtml(spu.title)}</h2>
        <p style="margin:0 0 14px;font-size:14px;color:var(--ink-secondary)">${escapeHtml(spu.subTitle)}</p>

        <div class="box-panel">
          <div style="display:flex;align-items:baseline;gap:12px;flex-wrap:wrap">
            <span style="font-size:28px;font-weight:700;letter-spacing:-0.02em">${fmtMoney(sku.price)}</span>
            <span class="markup-tag">${escapeHtml(t('markupBadge'))}</span>
          </div>
          <div style="font-size:13px;color:var(--ink-secondary);margin-top:4px">
            ${t('detailOfficialRef', { official: fmtYuanShort(sku.officialPrice), avail: sku.availableStock, locked: sku.lockedStock })}
          </div>
        </div>

        <div style="font-size:13px;font-weight:600;margin-bottom:8px">${escapeHtml(t('selectSpecHeading'))}</div>
        <div class="sku-list">
          ${skus.map(s => `
            <button class="sku-option ${s.id === sku.id ? 'selected' : ''}" data-sku="${s.id}">
              <div>
                <div style="font-weight:600;font-size:14px">${escapeHtml(window.I18N.locSpec(s.specLabel))}</div>
                <div style="font-size:11.5px;color:var(--ink-muted)">${escapeHtml(t('inStockUnit', { n: s.availableStock }))}</div>
              </div>
              <div class="sku-opt-price">
                <strong>${fmtMoney(s.price)}</strong>
                <small>${escapeHtml(t('officialShortTag', { price: fmtYuanShort(s.officialPrice) }))}</small>
              </div>
            </button>
          `).join('')}
        </div>

        <div class="qty-row">
          <span style="font-size:13.5px;font-weight:500">${escapeHtml(t('qtyLabel'))}</span>
          <div class="stepper">
            <button id="btn-qty-minus">-</button>
            <span id="detail-qty-val">${state.detailQty}</span>
            <button id="btn-qty-plus">+</button>
          </div>
        </div>

        <div class="detail-actions">
          <button id="btn-add-cart" class="btn-secondary" ${sku.availableStock <= 0 ? 'disabled' : ''}>${escapeHtml(t('addToBag'))}</button>
          <button id="btn-buy-now" class="btn-primary" ${sku.availableStock <= 0 ? 'disabled' : ''}>${escapeHtml(t('buyNow'))}</button>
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
      showToast(t('addedToBag'));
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
    body.innerHTML = `<div style="text-align:center;padding:40px 10px"><p style="color:var(--ink-secondary)">${escapeHtml(t('bagLoginPrompt'))}</p><button class="btn-primary" id="btn-cart-login">${escapeHtml(t('bagLoginBtn'))}</button></div>`;
    document.getElementById('btn-cart-login').addEventListener('click', () => { closeModal('drawer-cart'); openAuthModal(); });
    document.getElementById('cart-total-display').textContent = fmtMoney(0);
    return;
  }
  if (!state.cart.length) {
    body.innerHTML = `<div style="text-align:center;padding:48px 10px;color:var(--ink-secondary)">${escapeHtml(t('bagEmpty'))}</div>`;
    document.getElementById('cart-total-display').textContent = fmtMoney(0);
    return;
  }
  const checkedTotal = state.cart.filter(i => i.checked).reduce((s, i) => s + i.subtotal, 0);
  document.getElementById('cart-total-display').textContent = fmtMoney(checkedTotal);
  body.innerHTML = state.cart.map(it => `
    <div class="cart-row">
      <input type="checkbox" ${it.checked ? 'checked' : ''} data-check="${it.skuId}" />
      <img src="${it.imageUrl}" alt="" style="background:#fff;object-fit:contain" />
      <div class="cart-info">
        <h4>${escapeHtml(window.I18N.locSpuTitleById(it.spuId, it.spuTitle))}</h4>
        <p>${escapeHtml(window.I18N.locSpec(it.specLabel))} · ${escapeHtml(t('officialShortTag', { price: fmtYuanShort(it.officialPrice) }))}</p>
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
  const usableCoupons = state.myCoupons
    .filter(c => c.status === 'UNUSED' && p.totalAmount >= c.minThreshold)
    .map(c => window.I18N.locCoupon(c));
  const body = document.getElementById('checkout-body');
  body.innerHTML = `
    <h2 style="margin:0 0 16px">${escapeHtml(t('checkoutTitle'))}</h2>
    <div class="box-panel">
      <div style="font-size:13px;font-weight:600;margin-bottom:8px">${escapeHtml(t('shippingAddr'))}</div>
      <select id="checkout-addr-select" style="width:100%;padding:10px;border-radius:8px;border:1px solid var(--border)">
        ${state.addresses.map(a => `
          <option value="${a.id}" ${a.id === ctx.addressId ? 'selected' : ''}>
            ${escapeHtml(a.receiverName)} ${escapeHtml(a.receiverPhone)} — ${escapeHtml(a.province + a.city + a.district + ' ' + a.detailAddress)}
          </option>
        `).join('')}
      </select>
    </div>

    <div class="box-panel">
      <div style="font-size:13px;font-weight:600;margin-bottom:8px">${escapeHtml(t('selectCouponTitle'))}</div>
      <select id="checkout-coupon-select" style="width:100%;padding:10px;border-radius:8px;border:1px solid var(--border)">
        <option value="">${escapeHtml(t('noCouponOpt', { n: usableCoupons.length }))}</option>
        ${usableCoupons.map(c => `
          <option value="${c.id}" ${c.id === ctx.userCouponId ? 'selected' : ''}>
            ${escapeHtml(t('couponOptFmt', { name: c.name, min: fmtYuanShort(c.minThreshold), disc: fmtYuanShort(c.discountAmount) }))}
          </option>
        `).join('')}
      </select>
    </div>

    <div style="margin-bottom:16px">
      ${p.lines.map(l => `
        <div class="order-item-row">
          <img src="${l.imageUrl}" alt="" style="background:#fff;object-fit:contain" />
          <div style="flex:1">
            <div style="font-weight:600;font-size:14px">${escapeHtml(window.I18N.locSpuTitleById(l.spuId, l.spuTitle))} · ${escapeHtml(window.I18N.locSpec(l.specLabel))}</div>
            <div style="font-size:12px;color:var(--ink-secondary)">
              ${escapeHtml(t('unitQtyRef', { unit: fmtMoney(l.unitPrice), qty: l.qty, official: fmtYuanShort(l.officialPrice) }))}
              ${l.discountAmount > 0 ? ` · <span style="color:var(--success)">${escapeHtml(t('couponSplitTag', { disc: fmtMoney(l.discountAmount) }))}</span>` : ''}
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
        ${escapeHtml(t('orderSummaryLine', { total: fmtMoney(p.totalAmount), disc: fmtMoney(p.discountAmount) }))}
      </div>
      <div style="font-size:22px;font-weight:700">${escapeHtml(t('actualPayLabel'))}${fmtMoney(p.payAmount)}</div>
    </div>

    <button id="btn-submit-order" class="btn-primary full-width">${escapeHtml(t('submitOrder'))}</button>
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
    btn.textContent = t('submittingOrder');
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
      btn.textContent = t('submitOrder');
    }
  });
}

function openCashier(order) {
  const body = document.getElementById('cashier-body');
  body.innerHTML = `
    <h3 style="margin:0 0 6px">${escapeHtml(t('cashierTitle'))}</h3>
    <p style="margin:0 0 18px;font-size:13px;color:var(--ink-secondary)">${escapeHtml(t('cashierOrderMeta', { orderNo: order.orderNo }))}</p>
    <div class="box-panel" style="text-align:center">
      <div style="font-size:12.5px;color:var(--ink-secondary)">${escapeHtml(t('cashierDueLabel'))}</div>
      <div style="font-size:32px;font-weight:700;margin:4px 0">${fmtMoney(order.payAmount)}</div>
      <div style="font-size:12px;color:var(--ink-muted)">${escapeHtml(t('cashierSandboxNote'))}</div>
    </div>
    <div style="display:grid;gap:10px">
      <button class="btn-primary full-width" data-pay="MOCK_ALIPAY">${escapeHtml(t('payAlipay'))}</button>
      <button class="btn-secondary full-width" data-pay="MOCK_WECHAT">${escapeHtml(t('payWechat'))}</button>
    </div>
  `;
  body.querySelectorAll('[data-pay]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        await api('/api/v1/payments/mock-pay/' + order.orderNo, {
          method: 'POST',
          body: JSON.stringify({ channel: btn.dataset.pay })
        });
        showToast(t('paySuccessToast'));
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
    wrap.innerHTML = `<div class="order-card" style="text-align:center"><p>${escapeHtml(t('ordersLoginPrompt'))}</p><button class="btn-primary" id="btn-ord-login">${escapeHtml(t('loginNow'))}</button></div>`;
    document.getElementById('btn-ord-login').addEventListener('click', openAuthModal);
    return;
  }
  const list = await api('/api/v1/orders?status=' + state.orderStatusFilter);
  if (!list.length) {
    wrap.innerHTML = `<div class="order-card" style="text-align:center;color:var(--ink-secondary)">${escapeHtml(t('noOrders'))}</div>`;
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
            <span style="margin-left:12px">${new Date(o.createdAt).toLocaleString(window.I18N.getLocale())}</span>
            ${o.expressNo ? `<span style="margin-left:12px;color:var(--accent)">${escapeHtml(o.expressCompany)} ${escapeHtml(o.expressNo)}</span>` : ''}
          </div>
          <span class="status-pill status-${o.orderStatus}">${escapeHtml(statusLabel(o.orderStatus))}</span>
        </div>
        <div style="font-size:12.5px;color:var(--ink-secondary);padding-top:10px">${escapeHtml(t('receiverPrefix'))}${escapeHtml(o.receiverSnapshot)}</div>
        ${v.items.map(it => `
          <div class="order-item-row">
            <img src="${it.imageUrl}" alt="" style="background:#fff;object-fit:contain" />
            <div style="flex:1">
              <div style="font-weight:600;font-size:14px">${escapeHtml(window.I18N.locSpuTitleById(it.spuId, it.spuTitle))} · ${escapeHtml(window.I18N.locSpec(it.specLabel))}</div>
              <div style="font-size:12px;color:var(--ink-secondary)">
                ${escapeHtml(t('orderItemLine', { unit: fmtMoney(it.unitPrice), qty: it.qty, disc: fmtMoney(it.discountAmount), pay: fmtMoney(it.payAmount) }))}
              </div>
            </div>
            <div>
              ${it.afterSaleStatus === 'REFUNDED' ? `<span class="status-pill">${escapeHtml(t('refundedPill', { amt: fmtMoney(it.refundedAmount) }))}</span>` :
                it.afterSaleStatus === 'PENDING' ? `<span class="status-pill status-PENDING_PAY">${escapeHtml(t('afterSalePending'))}</span>` :
                canRefund ? `<button class="btn-outline btn-sm" data-refund-item="${it.id}">${escapeHtml(t('applyRefundBtn'))}</button>` : ''}
            </div>
          </div>
        `).join('')}
        <div class="order-foot">
          <div>${t('orderFootSummary', { total: fmtMoney(o.totalAmount), disc: fmtMoney(o.discountAmount), pay: fmtMoney(o.payAmount) })}</div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            ${o.orderStatus === 'PENDING_PAY' ? `<button class="btn-primary btn-sm" data-pay-order="${o.orderNo}">${escapeHtml(t('payNowBtn'))}</button><button class="btn-danger btn-sm" data-cancel-order="${o.orderNo}">${escapeHtml(t('cancelOrderBtn'))}</button>` : ''}
            ${o.orderStatus === 'SHIPPED' ? `<button class="btn-primary btn-sm" data-recv-order="${o.orderNo}">${escapeHtml(t('confirmReceiveBtn'))}</button>` : ''}
            <button class="btn-secondary btn-sm" data-buy-again="${o.orderNo}">${escapeHtml(t('buyAgainBtn'))}</button>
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
      showToast(t('orderCanceledToast'));
      loadMyOrders();
      loadProducts();
    });
  });
  wrap.querySelectorAll('[data-recv-order]').forEach(btn => {
    btn.addEventListener('click', async () => {
      await api('/api/v1/orders/' + btn.dataset.recvOrder + '/confirm-receive', { method: 'POST' });
      showToast(t('receivedToast'));
      loadMyOrders();
    });
  });
  wrap.querySelectorAll('[data-buy-again]').forEach(btn => {
    btn.addEventListener('click', async () => {
      await api('/api/v1/orders/' + btn.dataset.buyAgain + '/buy-again', { method: 'POST' });
      await loadCart();
      showToast(t('buyAgainToast'));
      renderCartDrawer();
      openModal('drawer-cart');
    });
  });
  wrap.querySelectorAll('[data-refund-item]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        await api('/api/v1/after-sales', {
          method: 'POST',
          body: JSON.stringify({ orderItemId: Number(btn.dataset.refundItem), type: 'REFUND_ONLY', reason: t('refundDefaultReason') })
        });
        showToast(t('refundAppliedToast'));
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
    panel.innerHTML = `<div class="order-card" style="text-align:center"><p>${escapeHtml(t('adminNeedAuth'))}</p></div>`;
    return;
  }
  const stats = await api('/admin-api/v1/dashboard');
  kpi.innerHTML = `
    <div class="kpi-card"><div class="kpi-label">${escapeHtml(t('kpiGmv'))}</div><div class="kpi-value">${fmtMoney(stats.gmvCents)}</div></div>
    <div class="kpi-card"><div class="kpi-label">${escapeHtml(t('kpiOrders'))}</div><div class="kpi-value">${stats.totalOrders}</div></div>
    <div class="kpi-card"><div class="kpi-label">${escapeHtml(t('kpiToShip'))}</div><div class="kpi-value" style="color:var(--accent)">${stats.toShipCount}</div></div>
    <div class="kpi-card"><div class="kpi-label">${escapeHtml(t('kpiPendingRefund'))}</div><div class="kpi-value" style="color:var(--danger)">${stats.pendingRefundCount}</div></div>
  `;

  if (state.adminTab === 'orders') {
    const orders = await api('/admin-api/v1/orders');
    panel.innerHTML = `
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>${escapeHtml(t('thOrderNo'))}</th><th>${escapeHtml(t('thStatus'))}</th><th>${escapeHtml(t('thPayAmount'))}</th><th>${escapeHtml(t('thReceiver'))}</th><th>${escapeHtml(t('thExpress'))}</th><th>${escapeHtml(t('thAction'))}</th></tr></thead>
          <tbody>
            ${orders.map(v => `
              <tr>
                <td><strong>${escapeHtml(v.order.orderNo)}</strong></td>
                <td><span class="status-pill status-${v.order.orderStatus}">${escapeHtml(statusLabel(v.order.orderStatus))}</span></td>
                <td>${fmtMoney(v.order.payAmount)}</td>
                <td>${escapeHtml(v.order.receiverSnapshot)}</td>
                <td>${v.order.expressNo ? escapeHtml(v.order.expressCompany + ' ' + v.order.expressNo) : '-'}</td>
                <td>
                  ${v.order.orderStatus === 'PAID' ? `<button class="btn-primary btn-sm" data-ship="${v.order.orderNo}">${escapeHtml(t('shipBtn'))}</button>` : '-'}
                </td>
              </tr>
            `).join('') || `<tr><td colspan="6" style="text-align:center;color:var(--ink-secondary)">${escapeHtml(t('noAdminOrders'))}</td></tr>`}
          </tbody>
        </table>
      </div>
    `;
    panel.querySelectorAll('[data-ship]').forEach(btn => {
      btn.addEventListener('click', async () => {
        await api('/admin-api/v1/orders/' + btn.dataset.ship + '/ship', {
          method: 'POST',
          body: JSON.stringify({ expressCompany: 'SF Express' })
        });
        showToast(t('shipSuccessToast'));
        loadAdminView();
      });
    });
  } else if (state.adminTab === 'aftersales') {
    const list = await api('/admin-api/v1/after-sales');
    panel.innerHTML = `
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>${escapeHtml(t('thAsNo'))}</th><th>${escapeHtml(t('thOrigOrder'))}</th><th>${escapeHtml(t('thApplyAmt'))}</th><th>${escapeHtml(t('thReason'))}</th><th>${escapeHtml(t('thStatus'))}</th><th>${escapeHtml(t('thReview'))}</th></tr></thead>
          <tbody>
            ${list.map(a => `
              <tr>
                <td><strong>${escapeHtml(a.afterSaleNo)}</strong></td>
                <td>${escapeHtml(a.orderNo)}</td>
                <td><strong>${fmtMoney(a.applyAmount)}</strong></td>
                <td>${escapeHtml(a.reason)}</td>
                <td><span class="status-pill">${escapeHtml(a.status)}</span></td>
                <td>
                  ${a.status === 'PENDING' ? `
                    <button class="btn-primary btn-sm" data-as-ok="${a.id}">${escapeHtml(t('approveRefundBtn'))}</button>
                    <button class="btn-danger btn-sm" data-as-no="${a.id}">${escapeHtml(t('rejectBtn'))}</button>
                  ` : '-'}
                </td>
              </tr>
            `).join('') || `<tr><td colspan="6" style="text-align:center;color:var(--ink-secondary)">${escapeHtml(t('noAfterSales'))}</td></tr>`}
          </tbody>
        </table>
      </div>
    `;
    panel.querySelectorAll('[data-as-ok]').forEach(b => b.addEventListener('click', async () => {
      await api('/admin-api/v1/after-sales/' + b.dataset.asOk + '/handle', { method: 'POST', body: JSON.stringify({ approve: true }) });
      showToast(t('approvedRefundToast'));
      loadAdminView();
      loadProducts();
    }));
    panel.querySelectorAll('[data-as-no]').forEach(b => b.addEventListener('click', async () => {
      await api('/admin-api/v1/after-sales/' + b.dataset.asNo + '/handle', { method: 'POST', body: JSON.stringify({ approve: false }) });
      showToast(t('rejectedRefundToast'));
      loadAdminView();
    }));
  } else {
    const skus = await api('/admin-api/v1/skus');
    panel.innerHTML = `
      <div class="box-panel" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px">
        <div>
          <strong>${escapeHtml(t('markupPanelTitle'))}</strong>
          <div style="font-size:12.5px;color:var(--ink-secondary)">${escapeHtml(t('markupPanelDesc', { n: skus.length }))}</div>
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          <input id="markup-pct-input" type="number" value="10" style="width:80px;padding:7px 10px;border-radius:8px;border:1px solid var(--border)" />
          <span>%</span>
          <button id="btn-apply-markup" class="btn-primary btn-sm">${escapeHtml(t('applyAllStoreBtn'))}</button>
        </div>
      </div>
      <div class="data-table-wrap">
        <table class="data-table">
          <thead><tr><th>${escapeHtml(t('thSkuCode'))}</th><th>${escapeHtml(t('thProduct'))}</th><th>${escapeHtml(t('thSpec'))}</th><th>${escapeHtml(t('thOfficialPrice'))}</th><th>${escapeHtml(t('thMallPrice'))}</th><th>${escapeHtml(t('thStockTriple'))}</th><th>${escapeHtml(t('thRestock'))}</th></tr></thead>
          <tbody>
            ${skus.map(s => `
              <tr>
                <td><code>${escapeHtml(s.skuCode)}</code></td>
                <td>${escapeHtml(window.I18N.locSpuTitleById(s.spuId, s.spuTitle))}</td>
                <td>${escapeHtml(window.I18N.locSpec(s.specLabel))}</td>
                <td>${fmtYuanShort(s.officialPrice)}</td>
                <td><strong>${fmtMoney(s.price)}</strong></td>
                <td>${s.totalStock} / ${s.lockedStock} / <strong>${s.availableStock}</strong></td>
                <td><button class="btn-outline btn-sm" data-restock="${s.skuId}" data-cur="${s.totalStock}">${escapeHtml(t('restockBtn'))}</button></td>
              </tr>
            `).join('')}
          </tbody>
        </table>
      </div>
    `;
    document.getElementById('btn-apply-markup').addEventListener('click', async () => {
      const pct = Number(document.getElementById('markup-pct-input').value);
      const res = await api('/admin-api/v1/pricing/apply-markup', { method: 'POST', body: JSON.stringify({ markupPercent: pct }) });
      showToast(t('markupAppliedToast', { sign: pct >= 0 ? '+' : '', pct, n: res.updatedSkuCount }));
      loadAdminView();
      loadProducts();
    });
    panel.querySelectorAll('[data-restock]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const nextTotal = Number(btn.dataset.cur) + 20;
        await api('/admin-api/v1/skus/' + btn.dataset.restock, { method: 'PATCH', body: JSON.stringify({ totalStock: nextTotal }) });
        showToast(t('restockToast'));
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
      <h3 style="margin:0 0 12px">${escapeHtml(t('authCurrentTitle'))}</h3>
      <div class="box-panel">
        <div><strong>${escapeHtml(state.member.nickname)}</strong> (${escapeHtml(state.member.username)})</div>
        <div style="font-size:12.5px;color:var(--ink-secondary);margin-top:4px">${escapeHtml(t('authRole'))}${state.member.role}</div>
      </div>
      <div style="display:grid;gap:10px">
        <button id="btn-switch-buyer" class="btn-secondary">${escapeHtml(t('switchBuyer'))}</button>
        <button id="btn-switch-admin" class="btn-secondary">${escapeHtml(t('switchAdmin'))}</button>
        <button id="btn-do-logout" class="btn-danger">${escapeHtml(t('logoutBtn'))}</button>
      </div>
    `;
    document.getElementById('btn-switch-buyer').addEventListener('click', () => quickLogin('demo', 'Demo@2026'));
    document.getElementById('btn-switch-admin').addEventListener('click', () => quickLogin('admin', 'Admin@2026'));
    document.getElementById('btn-do-logout').addEventListener('click', async () => {
      try { await api('/api/v1/auth/logout', { method: 'POST' }); } catch {}
      logoutLocal();
      closeModal('modal-auth');
      showToast(t('loggedOutToast'));
    });
  } else {
    body.innerHTML = `
      <h3 style="margin:0 0 6px">${escapeHtml(t('authModalTitle'))}</h3>
      <p style="margin:0 0 16px;font-size:13px;color:var(--ink-secondary)">${escapeHtml(t('authModalSub'))}</p>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:18px">
        <button id="btn-q-buyer" class="btn-secondary btn-sm">${escapeHtml(t('quickBuyerBtn'))}</button>
        <button id="btn-q-admin" class="btn-secondary btn-sm">${escapeHtml(t('quickAdminBtn'))}</button>
      </div>
      <div class="form-group"><label>${escapeHtml(t('usernameLabel'))}</label><input id="auth-user" placeholder="${escapeHtml(t('usernamePh'))}" /></div>
      <div class="form-group"><label>${escapeHtml(t('passwordLabel'))}</label><input id="auth-pass" type="password" placeholder="${escapeHtml(t('passwordPh'))}" /></div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:16px">
        <button id="btn-login-submit" class="btn-primary">${escapeHtml(t('loginBtn'))}</button>
        <button id="btn-reg-submit" class="btn-outline">${escapeHtml(t('registerBtn'))}</button>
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
        showToast(t('welcomeBackToast', { name: res.member.nickname }));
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
        showToast(t('registeredToast'));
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
    showToast(t('loggedInAsToast', { name: res.member.nickname }));
    if (state.currentView === 'admin') loadAdminView();
    if (state.currentView === 'orders') loadMyOrders();
  } catch (e) { showToast(e.message); }
}

function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, m => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m]));
}

// === Bootstrap ===
document.addEventListener('DOMContentLoaded', async () => {
  initLanguageSwitcher();
  applyStaticI18n();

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
    if (!state.cart.some(i => i.checked)) { showToast(t('selectAtLeastOne')); return; }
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
