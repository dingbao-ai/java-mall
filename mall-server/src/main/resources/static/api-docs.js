(() => {
  const LANGS = [
    { code: 'zh-CN', label: '简体中文' },
    { code: 'en',    label: 'English' },
    { code: 'zh-TW', label: '繁體中文' },
    { code: 'ja',    label: '日本語' },
    { code: 'ko',    label: '한국어' },
  ];

  const UI = {
    'zh-CN': {
      backStore: '← 返回商城',
      openapiJson: 'OpenAPI 3.0 JSON',
      searchPh: '搜索接口或路径 ( / )',
      overviewNav: '概览与接入指南',
      notSignedIn: '未认证',
      pgAuth: '快速鉴权 · Bearer Token',
      buyerBtn: 'Demo 买家',
      adminBtn: 'Admin 管理员',
      clearBtn: '清除',
      copyBtn: '复制',
      copiedBtn: '已复制 ✓',
      pgConsole: '在线调试响应',
      sendBtn: '发送请求 · Send Request',
      sendingBtn: '请求发送中...',
      respIdle: '// 选择左侧任意接口并点击上方按钮，即可向线上服务发起真实请求',
      overviewEyebrow: 'DEVELOPER DOCUMENTATION',
      overviewTitle: 'Java Mall REST API 参考手册',
      overviewLead: '基于 OpenAPI 3.0 标准自动生成，覆盖商品与库存、会员认证、购物袋、营销领券、零信任结算、防超卖锁库下单、沙箱支付、单品售后及运营管理后台全部 28 个 REST 接口。',
      baseUrl: '线上 Base URL',
      authScheme: '认证方式',
      moneyUnit: '金额精度规范',
      moneyUnitVal: '整型人民币「分」 (BIGINT cents)',
      pricingRule: 'Apple 2026 定价策略',
      pricingRuleVal: '官网价 × 1.10 (+10% 精确到分)',
      envelopeTitle: '统一响应信封 (Unified Response Envelope)',
      quickAuthTitle: '默认演示账号（可直接点击右侧按钮一键鉴权）',
      paramsTitle: '路径与查询参数',
      reqBodyTitle: '请求体 JSON (Request Body)',
      schemaTitle: '字段结构定义 (Schema)',
      noParams: '该接口无需额外参数。',
      authPublic: '公开访问 · Public',
      authMember: '需会员鉴权 · Bearer Member',
      authAdmin: '需管理员权限 · Bearer Admin',
      thField: '字段', thType: '类型', thReq: '必填', thValue: '调试值 / 说明',
      tokenUpdated: '// 登录成功！已自动将 Bearer Token 注入上方鉴权框\n',
    },
    'en': {
      backStore: '← Back to Store',
      openapiJson: 'OpenAPI 3.0 JSON',
      searchPh: 'Filter endpoints or paths ( / )',
      overviewNav: 'Overview & Quickstart',
      notSignedIn: 'Guest',
      pgAuth: 'Quick Auth · Bearer Token',
      buyerBtn: 'Demo Buyer',
      adminBtn: 'Admin',
      clearBtn: 'Clear',
      copyBtn: 'Copy',
      copiedBtn: 'Copied ✓',
      pgConsole: 'Live Console Response',
      sendBtn: 'Send Live Request',
      sendingBtn: 'Sending...',
      respIdle: '// Select any endpoint on the left and click Send to run a live API request',
      overviewEyebrow: 'DEVELOPER DOCUMENTATION',
      overviewTitle: 'Java Mall REST API Reference',
      overviewLead: 'Auto-synced with the live OpenAPI 3.0 specification covering all 28 REST endpoints: Apple 2026 Catalog, Member Auth, Shopping Bag, Launch Vouchers, Zero-Trust Checkout, Atomic Stock Lock, Sandbox Pay, Partial Refunds, and Merchant Admin.',
      baseUrl: 'Production Base URL',
      authScheme: 'Authentication',
      moneyUnit: 'Monetary Precision',
      moneyUnitVal: 'Integer RMB cents (BIGINT)',
      pricingRule: 'Apple 2026 Pricing',
      pricingRuleVal: 'Official Price × 1.10 (+10% exact)',
      envelopeTitle: 'Unified Response Envelope',
      quickAuthTitle: 'Demo Credentials (or use 1-Click buttons on the right)',
      paramsTitle: 'Path & Query Parameters',
      reqBodyTitle: 'Request Body (JSON)',
      schemaTitle: 'Body Schema Properties',
      noParams: 'This endpoint requires no parameters.',
      authPublic: 'Public Endpoint',
      authMember: 'Bearer Auth · Member',
      authAdmin: 'Bearer Auth · Admin Only',
      thField: 'Field', thType: 'Type', thReq: 'Required', thValue: 'Value / Description',
      tokenUpdated: '// Authenticated! Bearer token automatically saved for subsequent requests.\n',
    },
    'zh-TW': {
      backStore: '← 返回商城',
      openapiJson: 'OpenAPI 3.0 JSON',
      searchPh: '搜尋介面或路徑 ( / )',
      overviewNav: '概覽與串接指南',
      notSignedIn: '未驗證',
      pgAuth: '快速鑑權 · Bearer Token',
      buyerBtn: 'Demo 買家',
      adminBtn: 'Admin 管理員',
      clearBtn: '清除',
      copyBtn: '複製',
      copiedBtn: '已複製 ✓',
      pgConsole: '線上除錯回應',
      sendBtn: '發送請求 · Send Request',
      sendingBtn: '請求發送中...',
      respIdle: '// 選擇左側任意介面並點擊上方按鈕，即可向線上服務發起真實請求',
      overviewEyebrow: 'DEVELOPER DOCUMENTATION',
      overviewTitle: 'Java Mall REST API 參考手冊',
      overviewLead: '基於 OpenAPI 3.0 標準自動產生，涵蓋商品庫存、會員認證、購物袋、行銷領券、零信任結帳、原子鎖庫下單、沙盒支付、單品售後與營運後台全部 28 個 REST 介面。',
      baseUrl: '線上 Base URL',
      authScheme: '認證方式',
      moneyUnit: '金額精度規範',
      moneyUnitVal: '整型人民幣「分」 (BIGINT cents)',
      pricingRule: 'Apple 2026 定價策略',
      pricingRuleVal: '官網價 × 1.10 (+10% 精確到分)',
      envelopeTitle: '統一回應格式 (Response Envelope)',
      quickAuthTitle: '預設演示帳號（可直接點擊右側按鈕一鍵鑑權）',
      paramsTitle: '路徑與查詢參數',
      reqBodyTitle: '請求主體 JSON (Request Body)',
      schemaTitle: '欄位結構定義 (Schema)',
      noParams: '此介面無需額外參數。',
      authPublic: '公開存取 · Public',
      authMember: '需會員鑑權 · Bearer Member',
      authAdmin: '需管理員權限 · Bearer Admin',
      thField: '欄位', thType: '型別', thReq: '必填', thValue: '除錯值 / 說明',
      tokenUpdated: '// 登入成功！已自動將 Bearer Token 注入上方鑑權欄\n',
    },
    'ja': {
      backStore: '← ストアへ戻る',
      openapiJson: 'OpenAPI 3.0 JSON',
      searchPh: 'エンドポイントを検索 ( / )',
      overviewNav: '概要・クイックスタート',
      notSignedIn: '未認証',
      pgAuth: 'クイック認証 · Bearer Token',
      buyerBtn: 'Demo 購入者',
      adminBtn: 'Admin 管理者',
      clearBtn: 'クリア',
      copyBtn: 'コピー',
      copiedBtn: 'コピー済み ✓',
      pgConsole: 'ライブレスポンス',
      sendBtn: 'リクエスト送信 · Send',
      sendingBtn: '送信中...',
      respIdle: '// 左からエンドポイントを選び、上のボタンで実際の API を実行できます',
      overviewEyebrow: 'DEVELOPER DOCUMENTATION',
      overviewTitle: 'Java Mall REST API リファレンス',
      overviewLead: 'OpenAPI 3.0 仕様に完全準拠。商品・在庫・認証・バッグ・クーポン・ゼロトラスト決済・注文・返金・管理コンソールの全 28 エンドポイントを網羅。',
      baseUrl: '本番 Base URL',
      authScheme: '認証方式',
      moneyUnit: '金額単位',
      moneyUnitVal: '整数人民元セント (BIGINT cents)',
      pricingRule: 'Apple 2026 価格設定',
      pricingRuleVal: '公式価格 × 1.10 (+10% 正確計算)',
      envelopeTitle: '共通レスポンス形式',
      quickAuthTitle: 'デモアカウント（右側のボタンでワンクリック認証可能）',
      paramsTitle: 'パス / クエリパラメータ',
      reqBodyTitle: 'リクエストボディ (JSON)',
      schemaTitle: 'スキーマ定義',
      noParams: 'このエンドポイントにパラメータはありません。',
      authPublic: '公開 API · Public',
      authMember: '会員認証必須 · Bearer Member',
      authAdmin: '管理者専用 · Bearer Admin',
      thField: 'フィールド', thType: '型', thReq: '必須', thValue: '値 / 説明',
      tokenUpdated: '// 認証成功！Bearer トークンを自動保存しました\n',
    },
    'ko': {
      backStore: '← 스토어로 돌아가기',
      openapiJson: 'OpenAPI 3.0 JSON',
      searchPh: '엔드포인트 또는 경로 검색 ( / )',
      overviewNav: '개요 및 빠른 시작',
      notSignedIn: '미인증',
      pgAuth: '빠른 인증 · Bearer Token',
      buyerBtn: 'Demo 구매자',
      adminBtn: 'Admin 관리자',
      clearBtn: '초기화',
      copyBtn: '복사',
      copiedBtn: '복사됨 ✓',
      pgConsole: '실시간 응답 콘솔',
      sendBtn: '요청 보내기 · Send',
      sendingBtn: '전송 중...',
      respIdle: '// 왼쪽에서 엔드포인트를 선택하고 위 버튼을 눌러 실시간 API를 테스트하세요',
      overviewEyebrow: 'DEVELOPER DOCUMENTATION',
      overviewTitle: 'Java Mall REST API 레퍼런스',
      overviewLead: 'OpenAPI 3.0 표준 기반 전체 28개 REST 엔드포인트 문서. 상품/재고, 회원 인증, 장바구니, 쿠폰, 제로트러스트 정산, 원자적 재고 잠금, 결제, 부분 환불 및 관리자 API 지원.',
      baseUrl: '프로덕션 Base URL',
      authScheme: '인증 방식',
      moneyUnit: '금액 단위',
      moneyUnitVal: '정수 위안 센트 (BIGINT cents)',
      pricingRule: 'Apple 2026 가격 정책',
      pricingRuleVal: '공식가 × 1.10 (+10% 정밀 계산)',
      envelopeTitle: '통합 응답 형식 (Response Envelope)',
      quickAuthTitle: '데모 계정 (오른쪽 버튼으로 원클릭 인증)',
      paramsTitle: '경로 및 쿼리 파라미터',
      reqBodyTitle: '요청 본문 JSON (Request Body)',
      schemaTitle: '스키마 속성',
      noParams: '추가 파라미터가 필요하지 않습니다.',
      authPublic: '공개 API · Public',
      authMember: '회원 인증 필요 · Bearer Member',
      authAdmin: '관리자 전용 · Bearer Admin',
      thField: '필드', thType: '타입', thReq: '필수', thValue: '값 / 설명',
      tokenUpdated: '// 로그인 성공! Bearer 토큰이 자동 저장되었습니다\n',
    }
  };

  const TAG_LABELS = {
    'Catalog':          { 'zh-CN': '商品与类目', 'zh-TW': '商品與類目', ja: 'カタログ・商品', ko: '상품 카탈로그' },
    'Auth & Member':    { 'zh-CN': '会员认证与地址', 'zh-TW': '會員認證與地址', ja: '認証・会員', ko: '인증 및 회원' },
    'Shopping Bag':     { 'zh-CN': '购物袋', 'zh-TW': '購物袋', ja: 'ショッピングバッグ', ko: '장바구니' },
    'Coupons':          { 'zh-CN': '营销优惠券', 'zh-TW': '行銷優惠券', ja: 'クーポン', ko: '쿠폰 프로모션' },
    'Orders & Payment': { 'zh-CN': '结算、订单与支付', 'zh-TW': '結帳、訂單與支付', ja: '注文・決済', ko: '주문 및 결제' },
    'After-Sales':      { 'zh-CN': '售后与部分退款', 'zh-TW': '售後與部分退款', ja: 'アフター・返金', ko: '환불 및 A/S' },
    'Merchant Admin':   { 'zh-CN': '商家运营后台 API', 'zh-TW': '商家營運後台 API', ja: '管理者 API', ko: '관리자 API' },
  };

  const DEFAULT_PARAM_VALUES = {
    spuId: '101',
    skuId: '1',
    templateId: '2',
    orderNo: 'JM2026120508104934550001',
    id: '1',
    sort: 'default',
    status: 'ALL',
  };

  const EXAMPLE_BODIES = {
    'POST /api/v1/auth/login': { username: 'demo', password: 'Demo@2026' },
    'POST /api/v1/auth/register': { username: 'new_dev_user', password: 'Password@2026', nickname: 'Developer', phone: '13800138000' },
    'POST /api/v1/member/addresses': { receiverName: '张小明', receiverPhone: '13800138000', province: '上海市', city: '上海市', district: '浦东新区', detailAddress: '陆家嘴环路 1000 号', isDefault: true },
    'POST /api/v1/cart/items': { skuId: 1, qty: 1 },
    'PATCH /api/v1/cart/items/{skuId}': { qty: 2, checked: true },
    'POST /api/v1/orders/preview': { items: [{ skuId: 1, qty: 1 }], userCouponId: null },
    'POST /api/v1/orders': { items: [{ skuId: 1, qty: 1 }], addressId: 1, userCouponId: null, confirmToken: '<from-preview-api>', remark: 'API demo order', fromCart: false },
    'POST /api/v1/payments/mock-pay/{orderNo}': { channel: 'MOCK_ALIPAY' },
    'POST /api/v1/after-sales': { orderItemId: 1, type: 'REFUND_ONLY', reason: 'API test partial refund' },
    'PATCH /admin-api/v1/skus/{skuId}': { totalStock: 100 },
    'POST /admin-api/v1/pricing/apply-markup': { markupPercent: 10 },
    'POST /admin-api/v1/orders/{orderNo}/ship': { expressCompany: '顺丰速运', expressNo: 'SF202612058888' },
    'POST /admin-api/v1/after-sales/{id}/handle': { approve: true },
  };

  let lang = localStorage.getItem('jm_lang');
  if (!lang || !UI[lang]) lang = 'zh-CN';
  let spec = null;
  let endpoints = [];
  let selectedId = 'overview';
  let codeLang = 'curl';
  let token = localStorage.getItem('jm_token') || '';
  let member = JSON.parse(localStorage.getItem('jm_member') || 'null');
  let paramValues = {};
  let bodyText = '';

  const t = k => (UI[lang] && UI[lang][k]) || UI['zh-CN'][k] || k;
  const tagLabel = name => (TAG_LABELS[name] && TAG_LABELS[name][lang]) || name;
  const esc = s => String(s ?? '').replace(/[&<>"']/g, m => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m]));

  function setAuth(newToken, newMember) {
    token = newToken || '';
    member = newMember || null;
    if (token) {
      localStorage.setItem('jm_token', token);
      if (member) localStorage.setItem('jm_member', JSON.stringify(member));
    } else {
      localStorage.removeItem('jm_token');
      localStorage.removeItem('jm_member');
    }
    updateAuthBar();
    updateCodeSnippet();
  }

  function updateAuthBar() {
    document.getElementById('pg-token-input').value = token;
    const dot = document.getElementById('auth-dot');
    const txt = document.getElementById('auth-status-text');
    const tag = document.getElementById('pg-role-tag');
    if (token) {
      dot.classList.add('active');
      const role = member?.role || 'BEARER';
      txt.textContent = member ? `${member.username} (${role})` : 'Bearer Token';
      tag.textContent = role;
    } else {
      dot.classList.remove('active');
      txt.textContent = t('notSignedIn');
      tag.textContent = 'GUEST';
    }
  }

  function applyStaticUi() {
    document.documentElement.lang = lang;
    document.getElementById('link-back-store').textContent = t('backStore');
    document.getElementById('link-openapi-json').textContent = t('openapiJson');
    document.getElementById('endpoint-search').placeholder = t('searchPh');
    document.getElementById('lbl-pg-auth').textContent = t('pgAuth');
    document.getElementById('btn-auth-buyer').textContent = t('buyerBtn');
    document.getElementById('btn-auth-admin').textContent = t('adminBtn');
    document.getElementById('btn-auth-clear').textContent = t('clearBtn');
    document.getElementById('btn-copy-code').textContent = t('copyBtn');
    document.getElementById('lbl-pg-console').textContent = t('pgConsole');
    document.getElementById('btn-send-req').textContent = t('sendBtn');
    updateAuthBar();
  }

  function resolveRef(schema) {
    if (!schema) return null;
    if (schema.$ref && spec?.components?.schemas) {
      const name = schema.$ref.split('/').pop();
      return spec.components.schemas[name] || null;
    }
    return schema;
  }

  function parseSpec(s) {
    spec = s;
    if (s.info?.version) document.getElementById('spec-version').textContent = 'v' + s.info.version;
    const tagOrder = (s.tags || []).map(x => x.name);
    const list = [];
    for (const [path, methods] of Object.entries(s.paths || {})) {
      for (const [method, op] of Object.entries(methods)) {
        const m = method.toUpperCase();
        if (!['GET', 'POST', 'PUT', 'PATCH', 'DELETE'].includes(m)) continue;
        const tag = (op.tags && op.tags[0]) || 'General';
        const hasAuth = !!(op.security && op.security.length);
        const isAdmin = path.startsWith('/admin-api/');
        list.push({
          id: `${m} ${path}`,
          method: m,
          path,
          tag,
          summary: op.summary || path,
          description: op.description || '',
          parameters: (op.parameters || []).filter(p => p.in !== 'header'),
          requestBody: op.requestBody || null,
          auth: isAdmin ? 'admin' : (hasAuth ? 'member' : 'public'),
        });
      }
    }
    list.sort((a, b) => {
      const ia = tagOrder.indexOf(a.tag);
      const ib = tagOrder.indexOf(b.tag);
      if (ia !== ib) return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib);
      return a.path.localeCompare(b.path);
    });
    endpoints = list;
  }

  function renderSidebar() {
    const q = (document.getElementById('endpoint-search').value || '').trim().toLowerCase();
    const groups = new Map();
    for (const ep of endpoints) {
      if (q && !(ep.path.toLowerCase().includes(q) || ep.summary.toLowerCase().includes(q) || ep.tag.toLowerCase().includes(q))) {
        continue;
      }
      if (!groups.has(ep.tag)) groups.set(ep.tag, []);
      groups.get(ep.tag).push(ep);
    }
    let html = `<button class="nav-overview-btn ${selectedId === 'overview' ? 'active' : ''}" data-select="overview">${esc(t('overviewNav'))}</button>`;
    for (const [tag, eps] of groups.entries()) {
      html += `
        <div class="nav-group">
          <div class="nav-group-title"><span>${esc(tagLabel(tag))}</span><span>${eps.length}</span></div>
          ${eps.map(ep => `
            <button class="nav-ep-btn ${selectedId === ep.id ? 'active' : ''}" data-select="${esc(ep.id)}">
              <span class="method-badge m-${ep.method.toLowerCase()}">${ep.method}</span>
              <span class="nav-ep-label">${esc(ep.summary)}</span>
            </button>
          `).join('')}
        </div>
      `;
    }
    const nav = document.getElementById('sidebar-nav');
    nav.innerHTML = html;
    nav.querySelectorAll('[data-select]').forEach(btn => {
      btn.addEventListener('click', () => selectItem(btn.dataset.select));
    });
  }

  function selectItem(id) {
    selectedId = id;
    renderSidebar();
    if (id === 'overview') {
      renderOverview();
      document.getElementById('pg-resp-output').textContent = t('respIdle');
      document.getElementById('pg-resp-meta').innerHTML = '';
      updateCodeSnippet();
      return;
    }
    const ep = endpoints.find(x => x.id === id);
    if (!ep) return;
    paramValues = {};
    ep.parameters.forEach(p => {
      if (DEFAULT_PARAM_VALUES[p.name] !== undefined) paramValues[p.name] = DEFAULT_PARAM_VALUES[p.name];
      else paramValues[p.name] = '';
    });
    if (ep.requestBody) {
      const ex = EXAMPLE_BODIES[ep.id];
      if (ex) {
        bodyText = JSON.stringify(ex, null, 2);
      } else {
        const sch = resolveRef(ep.requestBody.content?.['application/json']?.schema);
        const obj = {};
        if (sch?.properties) {
          for (const [k, v] of Object.entries(sch.properties)) {
            obj[k] = v.type === 'integer' ? 1 : v.type === 'boolean' ? true : v.type === 'array' ? [] : '';
          }
        }
        bodyText = JSON.stringify(obj, null, 2);
      }
    } else {
      bodyText = '';
    }
    renderEndpoint(ep);
    updateCodeSnippet();
  }

  function renderOverview() {
    const main = document.getElementById('doc-main');
    const origin = window.location.origin;
    main.innerHTML = `
      <div class="doc-eyebrow">${esc(t('overviewEyebrow'))}</div>
      <h1 class="doc-h1">${esc(t('overviewTitle'))}</h1>
      <p class="doc-lead">${esc(t('overviewLead'))}</p>

      <div class="info-grid">
        <div class="info-card">
          <div class="info-card-label">${esc(t('baseUrl'))}</div>
          <div class="info-card-val">${esc(origin)}</div>
        </div>
        <div class="info-card">
          <div class="info-card-label">${esc(t('authScheme'))}</div>
          <div class="info-card-val">Authorization: Bearer &lt;token&gt;</div>
        </div>
        <div class="info-card">
          <div class="info-card-label">${esc(t('moneyUnit'))}</div>
          <div class="info-card-val">${esc(t('moneyUnitVal'))}</div>
        </div>
        <div class="info-card">
          <div class="info-card-label">${esc(t('pricingRule'))}</div>
          <div class="info-card-val">${esc(t('pricingRuleVal'))}</div>
        </div>
      </div>

      <div class="doc-section">
        <h2>${esc(t('envelopeTitle'))}</h2>
        <pre class="envelope-pre">{
  "code": 0,            // 0 = Success; 400/401/403/404/409/500 = Error
  "message": "ok",
  "data": { ... },
  "timestamp": 1796458126967
}</pre>
      </div>

      <div class="doc-section">
        <h2>${esc(t('quickAuthTitle'))}</h2>
        <table class="schema-table">
          <thead><tr><th>Role</th><th>Username</th><th>Password</th><th>Scope</th></tr></thead>
          <tbody>
            <tr><td><code>MEMBER</code></td><td><code>demo</code></td><td><code>Demo@2026</code></td><td>Cart, Coupons, Checkout, Orders, After-Sales</td></tr>
            <tr><td><code>ADMIN</code></td><td><code>admin</code></td><td><code>Admin@2026</code></td><td>Full Storefront + <code>/admin-api/v1/*</code></td></tr>
          </tbody>
        </table>
      </div>
    `;
  }

  function renderEndpoint(ep) {
    const main = document.getElementById('doc-main');
    const authCls = ep.auth === 'admin' ? 'auth-admin' : ep.auth === 'member' ? 'auth-member' : 'auth-public';
    const authLbl = ep.auth === 'admin' ? t('authAdmin') : ep.auth === 'member' ? t('authMember') : t('authPublic');
    const reqSchema = ep.requestBody ? resolveRef(ep.requestBody.content?.['application/json']?.schema) : null;
    const schemaRows = reqSchema?.properties
      ? Object.entries(reqSchema.properties).map(([name, prop]) => `
          <tr>
            <td><code>${esc(name)}</code></td>
            <td><code>${esc(prop.type || (prop.$ref ? prop.$ref.split('/').pop() : 'object'))}</code></td>
            <td>${(reqSchema.required || []).includes(name) ? 'Yes' : 'Optional'}</td>
            <td>${esc(prop.description || '-')}</td>
          </tr>
        `).join('')
      : '';

    main.innerHTML = `
      <div class="doc-eyebrow">${esc(tagLabel(ep.tag))}</div>
      <h1 class="doc-h1">${esc(ep.summary)}</h1>
      ${ep.description ? `<p class="doc-lead">${esc(ep.description)}</p>` : ''}

      <div class="endpoint-bar">
        <span class="method-badge m-${ep.method.toLowerCase()}">${ep.method}</span>
        <span class="endpoint-path">${esc(ep.path)}</span>
        <span class="auth-badge ${authCls}">${esc(authLbl)}</span>
      </div>

      <div class="doc-section">
        <h2>${esc(t('paramsTitle'))}</h2>
        ${ep.parameters.length ? `
          <table class="schema-table">
            <thead><tr><th>${esc(t('thField'))}</th><th>In</th><th>${esc(t('thReq'))}</th><th>${esc(t('thValue'))}</th></tr></thead>
            <tbody>
              ${ep.parameters.map(p => `
                <tr>
                  <td><code>${esc(p.name)}</code></td>
                  <td><code>${esc(p.in)}</code></td>
                  <td>${p.required ? 'Yes' : 'No'}</td>
                  <td>
                    <input class="param-input" data-param="${esc(p.name)}" value="${esc(paramValues[p.name] ?? '')}" placeholder="${esc(p.description || p.name)}" />
                    ${p.description ? `<div style="font-size:11.5px;color:var(--ink-3);margin-top:4px">${esc(p.description)}</div>` : ''}
                  </td>
                </tr>
              `).join('')}
            </tbody>
          </table>
        ` : `<div style="font-size:13.5px;color:var(--ink-3)">${esc(t('noParams'))}</div>`}
      </div>

      ${ep.requestBody ? `
        <div class="doc-section">
          <h2>${esc(t('reqBodyTitle'))}</h2>
          <textarea id="req-body-editor" class="body-editor" spellcheck="false">${esc(bodyText)}</textarea>
        </div>
      ` : ''}

      ${schemaRows ? `
        <div class="doc-section">
          <h2>${esc(t('schemaTitle'))}</h2>
          <table class="schema-table">
            <thead><tr><th>${esc(t('thField'))}</th><th>${esc(t('thType'))}</th><th>${esc(t('thReq'))}</th><th>Description</th></tr></thead>
            <tbody>${schemaRows}</tbody>
          </table>
        </div>
      ` : ''}
    `;

    main.querySelectorAll('[data-param]').forEach(inp => {
      inp.addEventListener('input', () => {
        paramValues[inp.dataset.param] = inp.value;
        updateCodeSnippet();
      });
    });
    const editor = document.getElementById('req-body-editor');
    if (editor) {
      editor.addEventListener('input', () => {
        bodyText = editor.value;
        updateCodeSnippet();
      });
    }
  }

  function buildTargetUrl(ep) {
    let p = ep.path;
    const qs = new URLSearchParams();
    for (const param of ep.parameters) {
      const val = (paramValues[param.name] || '').trim();
      if (param.in === 'path') {
        p = p.replace(`{${param.name}}`, encodeURIComponent(val || `{${param.name}}`));
      } else if (param.in === 'query' && val) {
        qs.set(param.name, val);
      }
    }
    const qstr = qs.toString();
    return window.location.origin + p + (qstr ? '?' + qstr : '');
  }

  function generateCode(ep) {
    const url = ep ? buildTargetUrl(ep) : `${window.location.origin}/api/v1/products`;
    const method = ep ? ep.method : 'GET';
    const hasBody = ep && ep.requestBody && bodyText.trim();
    const tokDisplay = token ? token : '<YOUR_BEARER_TOKEN>';
    const needsAuth = ep ? ep.auth !== 'public' : false;

    if (codeLang === 'curl') {
      const lines = [`curl -X ${method} "${url}"`];
      lines.push(`  -H "Accept: application/json"`);
      if (needsAuth || token) lines.push(`  -H "Authorization: Bearer ${tokDisplay}"`);
      if (hasBody) {
        lines.push(`  -H "Content-Type: application/json"`);
        lines.push(`  -d '${bodyText.trim().replace(/'/g, "'\\''")}'`);
      }
      return lines.join(' \\\n');
    }

    if (codeLang === 'java') {
      return `HttpClient client = HttpClient.newHttpClient();
HttpRequest.Builder req = HttpRequest.newBuilder()
    .uri(URI.create("${url}"))
    .header("Accept", "application/json")${(needsAuth || token) ? `\n    .header("Authorization", "Bearer ${tokDisplay}")` : ''}${hasBody ? `\n    .header("Content-Type", "application/json")\n    .method("${method}", HttpRequest.BodyPublishers.ofString("""\n${bodyText.trim()}\n    """))` : `\n    .method("${method}", HttpRequest.BodyPublishers.noBody())`};

HttpResponse<String> res = client.send(req.build(), HttpResponse.BodyHandlers.ofString());
System.out.println(res.body());`;
    }

    if (codeLang === 'js') {
      const headers = { Accept: 'application/json' };
      if (needsAuth || token) headers.Authorization = `Bearer ${tokDisplay}`;
      if (hasBody) headers['Content-Type'] = 'application/json';
      return `const res = await fetch("${url}", {
  method: "${method}",
  headers: ${JSON.stringify(headers, null, 2)}${hasBody ? `,\n  body: JSON.stringify(${bodyText.trim()})` : ''}
});
const json = await res.json();
console.log(json);`;
    }

    // python
    const hLines = [`"Accept": "application/json"`];
    if (needsAuth || token) hLines.push(`"Authorization": "Bearer ${tokDisplay}"`);
    return `import requests

resp = requests.request(
    "${method}",
    "${url}",
    headers={${hLines.join(', ')}}${hasBody ? `,\n    json=${bodyText.trim()}` : ''}
)
print(resp.status_code, resp.json())`;
  }

  function updateCodeSnippet() {
    const ep = selectedId === 'overview' ? null : endpoints.find(x => x.id === selectedId);
    document.getElementById('pg-code-output').textContent = generateCode(ep);
  }

  function highlightJson(obj) {
    const raw = typeof obj === 'string' ? obj : JSON.stringify(obj, null, 2);
    return esc(raw).replace(/("(\\u[a-zA-Z0-9]{4}|\\[^u]|[^\\"])*"(\s*:)?|\b(true|false|null)\b|-?\d+(?:\.\d*)?(?:[eE][+\-]?\d+)?)/g, m => {
      if (/^"/.test(m)) return /:$/.test(m) ? `<span class="jk">${m}</span>` : `<span class="js">${m}</span>`;
      if (/true|false|null/.test(m)) return `<span class="jb">${m}</span>`;
      return `<span class="jn">${m}</span>`;
    });
  }

  async function sendLiveRequest() {
    const ep = selectedId === 'overview'
      ? { method: 'GET', path: '/api/v1/products', parameters: [], requestBody: null, auth: 'public', id: 'GET /api/v1/products' }
      : endpoints.find(x => x.id === selectedId);
    if (!ep) return;

    const btn = document.getElementById('btn-send-req');
    const out = document.getElementById('pg-resp-output');
    const meta = document.getElementById('pg-resp-meta');
    btn.disabled = true;
    btn.textContent = t('sendingBtn');

    const url = buildTargetUrl(ep);
    const headers = { Accept: 'application/json' };
    if (token) headers.Authorization = 'Bearer ' + token;
    const opts = { method: ep.method, headers };
    if (ep.requestBody && bodyText.trim()) {
      headers['Content-Type'] = 'application/json';
      opts.body = bodyText;
    }

    const t0 = performance.now();
    try {
      const res = await fetch(url, opts);
      const ms = Math.round(performance.now() - t0);
      const txt = await res.text();
      const kb = txt.length > 1024 ? (txt.length / 1024).toFixed(1) + ' KB' : txt.length + ' B';
      meta.innerHTML = `<span class="${res.ok ? 'status-ok' : 'status-err'}">HTTP ${res.status}</span><span>${ms} ms</span><span>${kb}</span>`;
      try {
        const parsed = JSON.parse(txt);
        let prefix = '';
        if (ep.id === 'POST /api/v1/auth/login' && parsed?.code === 0 && parsed.data?.token) {
          setAuth(parsed.data.token, parsed.data.member);
          prefix = t('tokenUpdated');
        }
        out.innerHTML = esc(prefix) + highlightJson(parsed);
      } catch {
        out.textContent = txt;
      }
    } catch (e) {
      meta.innerHTML = `<span class="status-err">NETWORK ERROR</span>`;
      out.textContent = String(e);
    } finally {
      btn.disabled = false;
      btn.textContent = t('sendBtn');
    }
  }

  async function quickAuth(username, password) {
    try {
      const res = await fetch('/api/v1/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const json = await res.json();
      if (json.code === 0 && json.data?.token) {
        setAuth(json.data.token, json.data.member);
        document.getElementById('pg-resp-output').innerHTML = esc(t('tokenUpdated')) + highlightJson(json);
      }
    } catch {}
  }

  document.addEventListener('DOMContentLoaded', async () => {
    const langSel = document.getElementById('dev-lang-select');
    langSel.innerHTML = LANGS.map(l => `<option value="${l.code}">${l.label}</option>`).join('');
    langSel.value = lang;
    langSel.addEventListener('change', () => {
      lang = langSel.value;
      localStorage.setItem('jm_lang', lang);
      applyStaticUi();
      renderSidebar();
      if (selectedId === 'overview') renderOverview();
      else {
        const ep = endpoints.find(x => x.id === selectedId);
        if (ep) renderEndpoint(ep);
      }
    });

    document.getElementById('endpoint-search').addEventListener('input', renderSidebar);
    document.addEventListener('keydown', e => {
      if (e.key === '/' && !['INPUT', 'TEXTAREA'].includes(document.activeElement.tagName)) {
        e.preventDefault();
        document.getElementById('endpoint-search').focus();
      }
    });

    document.getElementById('pg-token-input').addEventListener('input', e => {
      token = e.target.value.trim();
      if (token) localStorage.setItem('jm_token', token);
      else localStorage.removeItem('jm_token');
      updateAuthBar();
      updateCodeSnippet();
    });

    document.getElementById('btn-auth-buyer').addEventListener('click', () => quickAuth('demo', 'Demo@2026'));
    document.getElementById('btn-auth-admin').addEventListener('click', () => quickAuth('admin', 'Admin@2026'));
    document.getElementById('btn-auth-clear').addEventListener('click', () => setAuth('', null));

    document.getElementById('code-lang-tabs').querySelectorAll('button').forEach(btn => {
      btn.addEventListener('click', () => {
        codeLang = btn.dataset.code;
        document.getElementById('code-lang-tabs').querySelectorAll('button').forEach(b => b.classList.toggle('active', b === btn));
        updateCodeSnippet();
      });
    });

    document.getElementById('btn-copy-code').addEventListener('click', async () => {
      const txt = document.getElementById('pg-code-output').textContent;
      await navigator.clipboard.writeText(txt).catch(() => {});
      const btn = document.getElementById('btn-copy-code');
      btn.textContent = t('copiedBtn');
      setTimeout(() => btn.textContent = t('copyBtn'), 1500);
    });

    document.getElementById('btn-send-req').addEventListener('click', sendLiveRequest);

    applyStaticUi();
    try {
      const res = await fetch('/openapi.json');
      parseSpec(await res.json());
      renderSidebar();
      renderOverview();
      updateCodeSnippet();
    } catch (e) {
      document.getElementById('doc-main').innerHTML = `<p style="color:#dc2626">Failed to load /openapi.json: ${esc(e.message)}</p>`;
    }
  });
})();
