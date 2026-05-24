/* =============================================
   AgroConnect POS — Application Logic
   Vanilla JavaScript SPA
   ============================================= */

'use strict';

// ─── State ───────────────────────────────────────
const State = {
  user: null,           // { username, type }
  currentTab: 0,
  products: [],
  cart: [],
  orders: [],
  accounts: [],
  organicFilter: false,
  categoryFilter: 'Todas',
  searchTerm: '',
};

// ─── Initial Data ─────────────────────────────────
const INITIAL_PRODUCTS = [
  { id:'1', name:'Tomates Cherry Orgánicos', farmer:'Finca El Verde', price:15000, unit:'kg', category:'Verduras', image:'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=400', organic:true, stock:50, location:'Vereda La Pradera, Cajicá', phone:'+57 310 234 5678' },
  { id:'2', name:'Aguacates Hass', farmer:'Huerto San Miguel', price:8500, unit:'kg', category:'Frutas', image:'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=400', organic:true, stock:30, location:'Vereda El Hato, Subachoque', phone:'+57 315 876 5432' },
  { id:'3', name:'Lechugas Hidropónicas', farmer:'Agrohidro del Valle', price:3500, unit:'unidad', category:'Hortalizas', image:'https://images.unsplash.com/photo-1622206151226-18ca2c9ab4a1?w=400', organic:false, stock:100, location:'Vereda Cerca de Piedra, Chía', phone:'+57 320 456 7890' },
  { id:'4', name:'Fresas Frescas', farmer:'Fresa del Campo', price:12000, unit:'kg', category:'Frutas', image:'https://images.unsplash.com/photo-1518635017498-87f514b751ba?w=400', organic:true, stock:25, location:'Vereda San Antonio, Tenjo', phone:'+57 311 987 6543' },
  { id:'5', name:'Zanahorias Orgánicas', farmer:'Tierra Fértil', price:4500, unit:'kg', category:'Verduras', image:'https://images.unsplash.com/photo-1598170845058-32b9d6a5da37?w=400', organic:true, stock:60, location:'Vereda El Mortiño, Tabio', phone:'+57 318 234 5678' },
  { id:'6', name:'Cilantro Fresco', farmer:'Hierbas Naturales', price:2000, unit:'unidad', category:'Hierbas Aromáticas', image:'https://images.unsplash.com/photo-1618375569909-3c8616cf7733?w=400', organic:true, stock:80, location:'Vereda Río Grande, Sopó', phone:'+57 312 654 3210' },
];

const INITIAL_ACCOUNTS = [
  { id:'1', username:'demo_farmer', password:'1234', type:'farmer', createdAt:new Date().toISOString(), active:true, location:'Vereda El Ejemplo, Zipaquirá', phone:'+57 300 123 4567' },
  { id:'2', username:'demo_distributor', password:'1234', type:'distributor', createdAt:new Date().toISOString(), active:true, location:'', phone:'' },
];

const CATEGORIES = ['Todas','Frutas','Verduras','Hortalizas','Legumbres','Cereales','Tubérculos','Hierbas Aromáticas','Otros'];
const UNITS = ['kg','lb','unidad','docena','caja','saco'];

// ─── Helpers ──────────────────────────────────────
const fmt = n => Number(n).toLocaleString('es-CO');
const uid = () => Date.now().toString(36) + Math.random().toString(36).slice(2);
const $ = id => document.getElementById(id);
const esc = s => String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');

function icon(name, size=18) {
  const icons = {
    sprout:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 20h10"/><path d="M10 20c5.5-2.5.8-6.4 3-9"/><path d="M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z"/><path d="M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z"/></svg>`,
    store:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m2 7 4.41-4.41A2 2 0 0 1 7.83 2h8.34a2 2 0 0 1 1.42.59L22 7"/><path d="M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8"/><path d="M15 22v-4a2 2 0 0 0-2-2h-2a2 2 0 0 0-2 2v4"/><path d="M2 7h20"/><path d="M22 7v3a2 2 0 0 1-2 2v0a2.7 2.7 0 0 1-1.59-.63.7.7 0 0 0-.82 0A2.7 2.7 0 0 1 16 12a2.7 2.7 0 0 1-1.59-.63.7.7 0 0 0-.82 0A2.7 2.7 0 0 1 12 12a2.7 2.7 0 0 1-1.59-.63.7.7 0 0 0-.82 0A2.7 2.7 0 0 1 8 12a2.7 2.7 0 0 1-1.59-.63.7.7 0 0 0-.82 0A2.7 2.7 0 0 1 4 12v0a2 2 0 0 1-2-2V7"/></svg>`,
    cart:     `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/><path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/></svg>`,
    logout:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>`,
    plus:     `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>`,
    chart:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>`,
    history:  `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/><path d="M3 3v5h5"/><path d="M12 7v5l4 2"/></svg>`,
    shield:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>`,
    edit:     `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z"/></svg>`,
    trash:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>`,
    phone:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07A19.5 19.5 0 0 1 4.99 12 19.79 19.79 0 0 1 1.99 3.33a2 2 0 0 1 1.68-2.18H6.5a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L7.91 8.5a16 16 0 0 0 6.6 6.6l1.21-1.21a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>`,
    package:  `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="16.5" y1="9.4" x2="7.5" y2="4.21"/><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/></svg>`,
    truck:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="3" width="15" height="13"/><polygon points="16 8 20 8 23 11 23 16 16 16 16 8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/></svg>`,
    check:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>`,
    search:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>`,
    users:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>`,
    dollar:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>`,
    alert:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>`,
    trend:    `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/></svg>`,
    usercheck:`<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><polyline points="16 11 18 13 22 9"/></svg>`,
    chevron:  `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"/></svg>`,
    clipboard:`<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><rect x="8" y="2" width="8" height="4" rx="1" ry="1"/></svg>`,
    credit:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="4" width="22" height="16" rx="2" ry="2"/><line x1="1" y1="10" x2="23" y2="10"/></svg>`,
    mappin:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>`,
    x:        `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>`,
    upload:   `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 16 12 12 8 16"/><line x1="12" y1="12" x2="12" y2="21"/><path d="M20.39 18.39A5 5 0 0 0 18 9h-1.26A8 8 0 1 0 3 16.3"/></svg>`,
  };
  return icons[name] || '';
}

// ─── Toast ────────────────────────────────────────
function toast(title, desc='', type='success') {
  const icons = { success:'✅', error:'❌', info:'ℹ️', warning:'⚠️' };
  const el = document.createElement('div');
  el.className = `toast toast-${type}`;
  el.innerHTML = `<span class="toast-icon">${icons[type]||'ℹ️'}</span><div><div class="toast-title">${esc(title)}</div>${desc ? `<div class="toast-desc">${esc(desc)}</div>` : ''}</div>`;
  $('toast-container').appendChild(el);
  setTimeout(() => el.remove(), 4000);
}

// ─── Modal helpers ────────────────────────────────
function openModal(id) { $(id).classList.add('open'); }
function closeModal(id){ $(id).classList.remove('open'); }
document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) e.target.classList.remove('open');
});

// ─── Routing / Views ──────────────────────────────
function render() {
  const app = $('app');
  if (!State.user) { renderLogin(); return; }
  renderShell();
  renderCurrentView();
}

function renderLogin() {
  $('app').innerHTML = `
<div id="login-view">
  <div class="login-card">
    <div class="login-logo">
      <div style="color:var(--primary)">${icon('sprout', 48)}</div>
      <h1>AgroConnect POS</h1>
      <p>Conectando el campo con la ciudad</p>
    </div>
    <hr class="login-divider">
    <div class="form-group" style="margin-bottom:20px">
      <label class="form-label">Tipo de cuenta:</label>
      <div class="toggle-group" id="type-toggle">
        <button class="toggle-btn active" data-type="farmer" onclick="selectType('farmer')">${icon('sprout',16)} Campesino</button>
        <button class="toggle-btn" data-type="distributor" onclick="selectType('distributor')">${icon('store',16)} Distribuidor</button>
        <button class="toggle-btn" data-type="admin" onclick="selectType('admin')">${icon('shield',16)} Admin</button>
      </div>
    </div>
    <div class="form-group" style="margin-bottom:14px">
      <label class="form-label">Usuario</label>
      <input class="input" id="login-user" type="text" placeholder="ej. demo_farmer" autocomplete="username">
    </div>
    <div class="form-group" style="margin-bottom:20px">
      <label class="form-label">Contraseña</label>
      <input class="input" id="login-pass" type="password" placeholder="••••••" autocomplete="current-password">
    </div>
    <button class="btn btn-primary w-full btn-lg" onclick="handleLogin()">
      ${icon('logout',18)} Iniciar Sesión
    </button>
    <p class="login-hint" id="login-hint">Demo: usuario "demo_farmer" / contraseña "1234"</p>
  </div>
</div>`;
  // Enter key
  ['login-user','login-pass'].forEach(id => {
    $(id).addEventListener('keydown', e => { if(e.key==='Enter') handleLogin(); });
  });
}

let _loginType = 'farmer';
function selectType(type) {
  _loginType = type;
  document.querySelectorAll('#type-toggle .toggle-btn').forEach(b => b.classList.toggle('active', b.dataset.type===type));
  const hints = { farmer:'Demo: usuario "demo_farmer" / contraseña "1234"', distributor:'Demo: usuario "demo_distributor" / contraseña "1234"', admin:'Admin: usuario "admin" / contraseña "admin123"' };
  $('login-hint').textContent = hints[type];
}

function handleLogin() {
  const username = $('login-user').value.trim();
  const password = $('login-pass').value;
  if (!username || !password) { toast('Completa todos los campos','','error'); return; }
  if (_loginType === 'admin') {
    if (username === 'admin' && password === 'admin123') {
      State.user = { username, type:'admin' };
      toast('Bienvenido Administrador','Panel de Administración');
      render(); return;
    }
    toast('Credenciales incorrectas','','error'); return;
  }
  const account = State.accounts.find(a => a.username===username && a.password===password && a.type===_loginType && a.active);
  if (!account) { toast('Cuenta no encontrada o inactiva','Verifica tus credenciales','error'); return; }
  State.user = { username, type:_loginType };
  toast(`Bienvenido ${username}`, _loginType==='farmer' ? 'Panel de Campesino' : 'Panel de Distribuidor');
  render();
}

function handleLogout() {
  State.user = null; State.cart = []; State.currentTab = 0;
  toast('Sesión cerrada','','info');
  render();
}

// ─── Shell (AppBar + Tabs) ────────────────────────
function renderShell() {
  const { user } = State;
  const typeLabel = { farmer:'Campesino', distributor:'Distribuidor', admin:'Administrador' };
  const cartCount = State.cart.reduce((s,i) => s+i.quantity, 0);

  let tabsHtml = '';
  if (user.type === 'admin') {
    tabsHtml = `<div class="tabs-bar"><div style="padding:13px 20px;color:rgba(255,255,255,0.85);display:flex;align-items:center;gap:8px;">${icon('shield',18)} Panel de Administración</div></div>`;
  } else if (user.type === 'farmer') {
    const tabs = [
      {label:'Panel POS', ico:'chart'},
      {label:'Publicar Producto', ico:'plus'},
      {label:'Mis Pedidos', ico:'clipboard'},
    ];
    tabsHtml = `<div class="tabs-bar">${tabs.map((t,i) => `<button class="tab-btn ${State.currentTab===i?'active':''}" onclick="switchTab(${i})">${icon(t.ico,18)} ${t.label}</button>`).join('')}</div>`;
  } else {
    const tabs = [
      {label:'Catálogo', ico:'store'},
      {label:`Carrito ${cartCount>0?`<span class="tab-badge">${cartCount}</span>`:''}`, ico:'cart'},
      {label:'Mis Pedidos', ico:'history'},
    ];
    tabsHtml = `<div class="tabs-bar">${tabs.map((t,i) => `<button class="tab-btn ${State.currentTab===i?'active':''}" onclick="switchTab(${i})">${icon(t.ico,18)} ${t.label}</button>`).join('')}</div>`;
  }

  $('app').innerHTML = `
<div id="appbar">
  <div class="appbar-top">
    <div class="appbar-logo">${icon('sprout',28)} AgroConnect POS</div>
    <span class="appbar-user">${esc(user.username)} (${typeLabel[user.type]})</span>
    <button class="btn btn-ghost btn-sm" style="color:#fff;margin-left:8px" onclick="handleLogout()">${icon('logout',16)} Salir</button>
  </div>
  ${tabsHtml}
</div>
<div id="main-content"></div>
<footer>© 2026 AgroConnect POS — Promoviendo la agricultura orgánica y sustentable</footer>
<div id="toast-container"></div>
${modalsHtml()}`;
}

function switchTab(i) {
  State.currentTab = i;
  // Re-render tabs only
  renderShell();
  renderCurrentView();
}

function renderCurrentView() {
  const { user, currentTab } = State;
  if (user.type === 'admin') { renderAdminPanel(); return; }
  if (user.type === 'farmer') {
    if (currentTab===0) renderFarmerPOS();
    else if (currentTab===1) renderFarmerView();
    else renderFarmerOrders();
  } else {
    if (currentTab===0) renderDistributorView();
    else if (currentTab===1) renderCartView();
    else renderOrderHistory();
  }
}

// ─── Modals HTML (defined once) ───────────────────
function modalsHtml() {
  return `
<!-- Product Edit/Add Modal -->
<div class="modal-overlay" id="modal-product">
  <div class="modal">
    <div class="modal-header">
      <span class="modal-title" id="modal-product-title">Editar Producto</span>
      <button class="modal-close" onclick="closeModal('modal-product')">${icon('x',18)}</button>
    </div>
    <div class="modal-body">
      <div class="form-row form-row-2" style="gap:14px;margin-bottom:14px">
        <div class="form-group">
          <label class="form-label">Nombre del Producto *</label>
          <input class="input" id="mp-name" placeholder="ej. Tomates orgánicos">
        </div>
        <div class="form-group">
          <label class="form-label">Categoría</label>
          <select class="select" id="mp-category">${CATEGORIES.filter(c=>c!=='Todas').map(c=>`<option>${c}</option>`).join('')}</select>
        </div>
      </div>
      <div class="form-row form-row-3" style="gap:14px;margin-bottom:14px">
        <div class="form-group">
          <label class="form-label">Precio (COP) *</label>
          <input class="input" id="mp-price" type="number" min="0" placeholder="15000">
        </div>
        <div class="form-group">
          <label class="form-label">Unidad</label>
          <select class="select" id="mp-unit">${UNITS.map(u=>`<option>${u}</option>`).join('')}</select>
        </div>
        <div class="form-group">
          <label class="form-label">Stock</label>
          <input class="input" id="mp-stock" type="number" min="0" placeholder="50">
        </div>
      </div>
      <div class="form-group" style="margin-bottom:14px">
        <label class="form-label">URL de imagen</label>
        <input class="input" id="mp-image" placeholder="https://images.unsplash.com/...">
      </div>
      <div class="form-row form-row-2" style="gap:14px;margin-bottom:14px">
        <div class="form-group">
          <label class="form-label">Ubicación (Vereda)</label>
          <input class="input" id="mp-location" placeholder="ej. Vereda La Pradera, Cajicá">
        </div>
        <div class="form-group">
          <label class="form-label">Contacto</label>
          <input class="input" id="mp-phone" placeholder="+57 310 123 4567">
        </div>
      </div>
      <label class="switch-label">
        <input class="switch-input" type="checkbox" id="mp-organic">
        <span class="switch-track"></span>
        Producto Orgánico Certificado
      </label>
    </div>
    <div class="modal-footer">
      <button class="btn btn-secondary" onclick="closeModal('modal-product')">Cancelar</button>
      <button class="btn btn-primary" onclick="saveProduct()" id="btn-save-product">Guardar</button>
    </div>
  </div>
</div>

<!-- Account Modal -->
<div class="modal-overlay" id="modal-account">
  <div class="modal">
    <div class="modal-header">
      <span class="modal-title" id="modal-account-title">Crear Cuenta</span>
      <button class="modal-close" onclick="closeModal('modal-account')">${icon('x',18)}</button>
    </div>
    <div class="modal-body">
      <div class="alert alert-info" style="margin-bottom:16px">ℹ️ Los datos de acceso serán enviados al usuario.</div>
      <div class="form-group" style="margin-bottom:14px">
        <label class="form-label">Nombre de Usuario *</label>
        <input class="input" id="ma-username" placeholder="ej. finca_elverde" id="ma-username">
      </div>
      <div class="form-group" style="margin-bottom:14px">
        <label class="form-label">Contraseña *</label>
        <input class="input" id="ma-password" type="password" placeholder="Mínimo 6 caracteres">
      </div>
      <div class="form-group" style="margin-bottom:14px">
        <label class="form-label">Tipo de Cuenta</label>
        <select class="select" id="ma-type" onchange="toggleFarmerFields()">
          <option value="farmer">🌱 Campesino</option>
          <option value="distributor">🏪 Distribuidor</option>
        </select>
      </div>
      <div id="farmer-extra-fields">
        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Ubicación (Vereda/Municipio) *</label>
          <input class="input" id="ma-location" placeholder="ej. Vereda La Pradera, Cajicá">
        </div>
        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Número de Contacto *</label>
          <input class="input" id="ma-phone" placeholder="+57 310 123 4567">
        </div>
      </div>
    </div>
    <div class="modal-footer">
      <button class="btn btn-secondary" onclick="closeModal('modal-account')">Cancelar</button>
      <button class="btn btn-primary" onclick="saveAccount()">Crear Cuenta</button>
    </div>
  </div>
</div>

<!-- Delivery Status Modal -->
<div class="modal-overlay" id="modal-delivery">
  <div class="modal" style="max-width:380px">
    <div class="modal-header">
      <span class="modal-title">Actualizar Estado de Entrega</span>
      <button class="modal-close" onclick="closeModal('modal-delivery')">${icon('x',18)}</button>
    </div>
    <div class="modal-body">
      <div class="form-group">
        <label class="form-label">Estado del Pedido</label>
        <select class="select" id="delivery-status-select">
          <option value="pending">📦 Pendiente</option>
          <option value="preparing">📦 Preparando Pedido</option>
          <option value="in_transit">🚚 En Camino</option>
          <option value="delivered">✅ Entregado</option>
        </select>
      </div>
    </div>
    <div class="modal-footer">
      <button class="btn btn-secondary" onclick="closeModal('modal-delivery')">Cancelar</button>
      <button class="btn btn-primary" onclick="applyDeliveryStatus()">Guardar Estado</button>
    </div>
  </div>
</div>`;
}

// ─── ADMIN PANEL ──────────────────────────────────
function renderAdminPanel() {
  const { accounts } = State;
  const farmerCount = accounts.filter(a=>a.type==='farmer').length;
  const distCount   = accounts.filter(a=>a.type==='distributor').length;
  const activeCount = accounts.filter(a=>a.active).length;

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header flex justify-between items-center" style="flex-wrap:wrap;gap:12px">
    <div>
      <h2>Panel de Administración</h2>
      <p class="text-muted">Gestiona las cuentas de campesinos y distribuidores</p>
    </div>
    <button class="btn btn-primary" onclick="openCreateAccount()">${icon('plus',18)} Crear Cuenta</button>
  </div>

  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div><div class="stat-label">Total Cuentas</div><div class="stat-value">${accounts.length}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('users',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Campesinos</div><div class="stat-value">${farmerCount}</div></div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">${icon('sprout',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Distribuidores</div><div class="stat-value">${distCount}</div></div>
      <div class="stat-icon" style="background:#dbeafe;color:#1d4ed8">${icon('store',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Cuentas Activas</div><div class="stat-value">${activeCount}</div></div>
      <div class="stat-icon" style="background:#e0f2fe;color:#0284c7">${icon('usercheck',24)}</div>
    </div>
  </div>

  <div class="card">
    <div class="card-header flex justify-between items-center" style="padding:20px 24px;border-bottom:1px solid var(--border)">
      <h3>Cuentas Registradas</h3>
    </div>
    <div class="table-wrapper">
      <table>
        <thead><tr>
          <th>Usuario</th><th>Tipo</th><th>Ubicación / Contacto</th><th>Fecha Creación</th><th style="text-align:center">Estado</th><th style="text-align:center">Acciones</th>
        </tr></thead>
        <tbody>
        ${accounts.length === 0 ? `<tr><td colspan="6" class="text-center text-muted" style="padding:40px">No hay cuentas registradas. Crea la primera cuenta para comenzar.</td></tr>` :
          accounts.map(a => `
          <tr>
            <td><strong>${esc(a.username)}</strong></td>
            <td>${a.type==='farmer' ? `<span class="chip chip-green">${icon('sprout',13)} Campesino</span>` : `<span class="chip chip-blue">${icon('store',13)} Distribuidor</span>`}</td>
            <td>
              ${a.type==='farmer' ? `<div class="text-sm">${esc(a.location||'N/A')}</div><div class="text-xs" style="color:var(--muted-fg)">${esc(a.phone||'Sin teléfono')}</div>` : `<span class="text-muted">—</span>`}
            </td>
            <td class="text-sm">${new Date(a.createdAt).toLocaleDateString('es-CO')}</td>
            <td style="text-align:center">
              <span class="chip ${a.active?'chip-green':'chip-gray'}" style="cursor:pointer" onclick="toggleAccount('${a.id}')" title="Click para cambiar estado">
                ${a.active ? '✓ Activa' : '✗ Inactiva'}
              </span>
            </td>
            <td style="text-align:center">
              <button class="btn btn-icon btn-ghost" title="Eliminar" onclick="deleteAccount('${a.id}','${esc(a.username)}')" style="color:var(--destructive)">${icon('trash',16)}</button>
            </td>
          </tr>`).join('')}
        </tbody>
      </table>
    </div>
  </div>
</div>`;
}

function openCreateAccount() {
  $('modal-account-title').textContent = 'Crear Nueva Cuenta';
  $('ma-username').value=''; $('ma-password').value=''; $('ma-location').value=''; $('ma-phone').value='';
  $('ma-type').value = 'farmer';
  $('ma-username').disabled = false;
  toggleFarmerFields();
  openModal('modal-account');
}

function toggleFarmerFields() {
  const isFarmer = $('ma-type').value === 'farmer';
  $('farmer-extra-fields').style.display = isFarmer ? '' : 'none';
}

function saveAccount() {
  const username = $('ma-username').value.trim();
  const password = $('ma-password').value;
  const type = $('ma-type').value;
  const location = $('ma-location').value.trim();
  const phone = $('ma-phone').value.trim();
  if (!username || !password) { toast('Usuario y contraseña son obligatorios','','error'); return; }
  if (type==='farmer' && (!location || !phone)) { toast('Para campesinos, ubicación y teléfono son obligatorios','','error'); return; }
  if (State.accounts.some(a=>a.username===username)) { toast('El nombre de usuario ya existe','','error'); return; }
  State.accounts.push({ id:uid(), username, password, type, createdAt:new Date().toISOString(), active:true, location, phone });
  toast('Cuenta creada exitosamente');
  closeModal('modal-account');
  renderAdminPanel();
}

function deleteAccount(id, username) {
  if (!confirm(`¿Eliminar la cuenta "${username}"?`)) return;
  State.accounts = State.accounts.filter(a=>a.id!==id);
  toast('Cuenta eliminada','','info');
  renderAdminPanel();
}

function toggleAccount(id) {
  State.accounts = State.accounts.map(a => a.id===id ? {...a, active:!a.active} : a);
  renderAdminPanel();
}

// ─── FARMER POS ───────────────────────────────────
function renderFarmerPOS() {
  const name = State.user.username;
  const products = State.products.filter(p => p.farmer===name);
  const totalVal = products.reduce((s,p) => s+(p.price*p.stock), 0);
  const lowStock = products.filter(p=>p.stock<10).length;
  const organic  = products.filter(p=>p.organic).length;

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header">
    <h2>Panel de Administración — ${esc(name)}</h2>
    <p class="text-muted">Gestiona tu inventario y visualiza estadísticas</p>
  </div>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div><div class="stat-label">Total Productos</div><div class="stat-value">${products.length}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('package',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Valor Inventario</div><div class="stat-value" style="font-size:1.2rem">$${fmt(totalVal)}</div></div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">${icon('dollar',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Stock Bajo</div><div class="stat-value" style="color:${lowStock>0?'var(--destructive)':'var(--primary-light)'}">${lowStock}</div></div>
      <div class="stat-icon" style="background:${lowStock>0?'#fee2e2':'#dcfce7'};color:${lowStock>0?'#b91c1c':'#2d5f2e'}">${icon('alert',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Productos Orgánicos</div><div class="stat-value">${organic}</div></div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">${icon('trend',24)}</div>
    </div>
  </div>
  <div class="card">
    <div class="card-header" style="padding:20px 24px;border-bottom:1px solid var(--border)"><h3>Inventario de Productos</h3></div>
    <div class="table-wrapper">
      <table>
        <thead><tr><th>Producto</th><th>Categoría</th><th>Ubicación/Contacto</th><th style="text-align:right">Precio</th><th style="text-align:center">Stock</th><th style="text-align:center">Tipo</th><th style="text-align:right">Valor Total</th><th style="text-align:center">Acciones</th></tr></thead>
        <tbody>
        ${products.length===0 ? `<tr><td colspan="8" class="text-center text-muted" style="padding:40px">No hay productos. Publica tu primer producto en la pestaña "Publicar".</td></tr>` :
          products.map(p=>`
          <tr>
            <td><div style="display:flex;align-items:center;gap:10px"><img src="${esc(p.image)}" onerror="this.src=''" style="width:44px;height:44px;object-fit:cover;border-radius:8px;background:var(--muted)"> <span>${esc(p.name)}</span></div></td>
            <td>${esc(p.category)}</td>
            <td><div class="text-sm">${esc(p.location)}</div><div class="text-xs" style="color:var(--muted-fg)">${esc(p.phone)}</div></td>
            <td style="text-align:right;white-space:nowrap">$${fmt(p.price)} / ${esc(p.unit)}</td>
            <td style="text-align:center">
              <div style="display:flex;align-items:center;gap:6px;justify-content:center">
                <span class="chip ${p.stock<10?'chip-red':'chip-green'}">${p.stock} ${esc(p.unit)}</span>
                <button class="btn btn-icon btn-ghost btn-sm" title="Agregar 10 unidades" onclick="addStock('${p.id}',10)">${icon('plus',14)}</button>
              </div>
            </td>
            <td style="text-align:center">${p.organic ? `<span class="chip chip-green">Orgánico</span>` : `<span class="chip chip-outline">Convencional</span>`}</td>
            <td style="text-align:right;white-space:nowrap">$${fmt(p.price*p.stock)} COP</td>
            <td style="text-align:center">
              <button class="btn btn-icon btn-ghost" title="Editar" onclick="openEditProduct('${p.id}')">${icon('edit',16)}</button>
              <button class="btn btn-icon btn-ghost" style="color:var(--destructive)" title="Eliminar" onclick="deleteProduct('${p.id}','${esc(p.name)}')">${icon('trash',16)}</button>
            </td>
          </tr>`).join('')}
        </tbody>
      </table>
    </div>
  </div>
</div>`;
}

function addStock(id, amt) {
  State.products = State.products.map(p => p.id===id ? {...p, stock:p.stock+amt} : p);
  toast(`Stock actualizado: +${amt} unidades`);
  renderFarmerPOS();
}

let _editProductId = null;
function openEditProduct(id) {
  const p = State.products.find(x=>x.id===id);
  if (!p) return;
  _editProductId = id;
  $('modal-product-title').textContent = 'Editar Producto';
  $('mp-name').value = p.name;
  $('mp-category').value = p.category;
  $('mp-price').value = p.price;
  $('mp-unit').value = p.unit;
  $('mp-stock').value = p.stock;
  $('mp-image').value = p.image;
  $('mp-location').value = p.location;
  $('mp-phone').value = p.phone;
  $('mp-organic').checked = p.organic;
  openModal('modal-product');
}

function saveProduct() {
  const name = $('mp-name').value.trim();
  const price = parseFloat($('mp-price').value);
  if (!name || isNaN(price)) { toast('Nombre y precio son obligatorios','','error'); return; }
  const updated = {
    id: _editProductId,
    name, price,
    category: $('mp-category').value,
    unit: $('mp-unit').value,
    stock: parseFloat($('mp-stock').value)||0,
    image: $('mp-image').value.trim()||'https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=400',
    location: $('mp-location').value.trim(),
    phone: $('mp-phone').value.trim(),
    organic: $('mp-organic').checked,
    farmer: State.products.find(p=>p.id===_editProductId)?.farmer || State.user.username,
  };
  State.products = State.products.map(p => p.id===_editProductId ? updated : p);
  toast('Producto actualizado exitosamente');
  closeModal('modal-product');
  renderFarmerPOS();
}

function deleteProduct(id, name) {
  if (!confirm(`¿Eliminar "${name}"?`)) return;
  State.products = State.products.filter(p=>p.id!==id);
  toast('Producto eliminado','','info');
  renderFarmerPOS();
}

// ─── FARMER VIEW (Publicar) ────────────────────────
function renderFarmerView() {
  const { user, products } = State;
  const account = State.accounts.find(a=>a.username===user.username && a.type==='farmer');
  const farmerProducts = products.filter(p=>p.farmer===user.username);

  $('main-content').innerHTML = `
<div class="container">
  <div class="card" style="margin-bottom:28px">
    <div class="card-body">
      <h2 style="display:flex;align-items:center;gap:10px;margin-bottom:20px">${icon('plus',28)} Publicar Nuevo Producto</h2>
      <div class="alert alert-success" style="margin-bottom:20px">
        <strong>Tu ubicación:</strong> ${esc(account?.location||'No configurada')} &nbsp;|&nbsp;
        <strong>Tu contacto:</strong> ${esc(account?.phone||'No configurado')}
        <div class="text-xs" style="margin-top:4px">Esta información se agregará automáticamente a tus productos</div>
      </div>
      <div class="form-row form-row-2" style="gap:16px;margin-bottom:16px">
        <div class="form-group">
          <label class="form-label">Nombre del Producto *</label>
          <input class="input" id="fv-name" placeholder="ej. Tomates orgánicos">
        </div>
        <div class="form-group">
          <label class="form-label">Categoría</label>
          <select class="select" id="fv-category">${CATEGORIES.filter(c=>c!=='Todas').map(c=>`<option>${c}</option>`).join('')}</select>
        </div>
      </div>
      <div class="form-row form-row-3" style="gap:16px;margin-bottom:16px">
        <div class="form-group">
          <label class="form-label">Precio (COP) *</label>
          <input class="input" id="fv-price" type="number" min="0" step="100" placeholder="15000">
        </div>
        <div class="form-group">
          <label class="form-label">Unidad</label>
          <select class="select" id="fv-unit">${UNITS.map(u=>`<option>${u}</option>`).join('')}</select>
        </div>
        <div class="form-group">
          <label class="form-label">Stock Disponible *</label>
          <input class="input" id="fv-stock" type="number" min="0" step="0.1" placeholder="50">
        </div>
      </div>
      <div class="form-group" style="margin-bottom:16px">
        <label class="form-label">${icon('upload',16)} URL de Imagen</label>
        <input class="input" id="fv-image" placeholder="https://images.unsplash.com/photo-...">
      </div>
      <div style="margin-bottom:20px">
        <label class="switch-label">
          <input class="switch-input" type="checkbox" id="fv-organic" checked>
          <span class="switch-track"></span>
          Producto Orgánico Certificado
        </label>
      </div>
      <button class="btn btn-primary btn-lg w-full" onclick="submitFarmerProduct()">
        ${icon('plus',20)} Publicar Producto
      </button>
    </div>
  </div>

  ${farmerProducts.length > 0 ? `
  <h3 style="margin-bottom:16px">Mis Productos Publicados (${farmerProducts.length})</h3>
  <div class="grid-3">
    ${farmerProducts.map(p => productCardHtml(p, false)).join('')}
  </div>` : ''}
</div>`;
}

function submitFarmerProduct() {
  const name  = $('fv-name').value.trim();
  const price = parseFloat($('fv-price').value);
  const stock = parseFloat($('fv-stock').value);
  if (!name || isNaN(price) || isNaN(stock)) { toast('Completa los campos obligatorios','','error'); return; }
  const account = State.accounts.find(a=>a.username===State.user.username && a.type==='farmer');
  const p = {
    id: uid(), name, price, stock,
    category: $('fv-category').value,
    unit: $('fv-unit').value,
    image: $('fv-image').value.trim() || 'https://images.unsplash.com/photo-1464226184884-fa280b87c399?w=400',
    organic: $('fv-organic').checked,
    farmer: State.user.username,
    location: account?.location || 'Ubicación no especificada',
    phone: account?.phone || 'Sin contacto',
  };
  State.products.push(p);
  toast('Producto publicado exitosamente', `${p.name} ya está en el catálogo`);
  renderFarmerView();
}

// ─── FARMER ORDERS ────────────────────────────────
function renderFarmerOrders() {
  const { user, orders } = State;
  const farmerOrders = orders.filter(o => o.items.some(i=>i.farmer===user.username));
  const delivered    = farmerOrders.filter(o=>o.deliveryStatus==='delivered').length;
  const inTransit    = farmerOrders.filter(o=>o.deliveryStatus==='in_transit').length;
  const preparing    = farmerOrders.filter(o=>o.deliveryStatus==='preparing').length;

  const statusChip = (s) => {
    const map = { pending:'chip-gray', preparing:'chip-blue', in_transit:'chip-orange', delivered:'chip-green' };
    const labels = { pending:'Pendiente', preparing:'Preparando', in_transit:'En Camino', delivered:'Entregado' };
    return `<span class="chip ${map[s]||'chip-gray'}">${labels[s]||s}</span>`;
  };

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header">
    <h2>Mis Pedidos — ${esc(user.username)}</h2>
  </div>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div><div class="stat-label">Total Pedidos</div><div class="stat-value">${farmerOrders.length}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('package',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Preparando</div><div class="stat-value" style="color:var(--info)">${preparing}</div></div>
      <div class="stat-icon" style="background:#dbeafe;color:#1d4ed8">${icon('package',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">En Camino</div><div class="stat-value" style="color:var(--warning)">${inTransit}</div></div>
      <div class="stat-icon" style="background:#ffedd5;color:#c2410c">${icon('truck',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Entregados</div><div class="stat-value" style="color:var(--primary-light)">${delivered}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('check',24)}</div>
    </div>
  </div>

  ${farmerOrders.length===0 ? `
    <div class="card"><div class="empty-state">
      <div class="empty-icon">📦</div>
      <h3>No hay pedidos registrados</h3>
      <p>Cuando los distribuidores compren tus productos aparecerán aquí</p>
    </div></div>` :
    farmerOrders.map(order => {
      const farmerItems = order.items.filter(i=>i.farmer===user.username);
      const farmerTotal = farmerItems.reduce((s,i)=>s+(i.price*i.quantity),0);
      return `
      <div class="accordion" id="fo-${order.id}">
        <div class="accordion-header" onclick="toggleAccordion('fo-${order.id}')">
          <div style="display:flex;align-items:center;gap:20px;flex:1">
            <div>
              <div class="font-semibold">Pedido #${esc(order.orderNumber)}</div>
              <div class="text-muted text-xs">${new Date(order.date).toLocaleDateString('es-CO',{year:'numeric',month:'long',day:'numeric',hour:'2-digit',minute:'2-digit'})}</div>
            </div>
            ${statusChip(order.deliveryStatus||'pending')}
          </div>
          <div style="text-align:right;margin-right:8px">
            <div class="text-xs text-muted">Total de tus productos</div>
            <div class="font-semibold text-primary">$${fmt(farmerTotal)} COP</div>
          </div>
          <span class="accordion-chevron">${icon('chevron',18)}</span>
        </div>
        <div class="accordion-body">
          <div style="display:grid;grid-template-columns:1fr 320px;gap:24px" class="fo-grid">
            <div>
              <h4 style="margin-bottom:12px">Tus Productos en este Pedido</h4>
              <div class="table-wrapper">
                <table>
                  <thead><tr><th>Producto</th><th style="text-align:right">Precio</th><th style="text-align:center">Cantidad</th><th style="text-align:right">Subtotal</th></tr></thead>
                  <tbody>
                    ${farmerItems.map(it=>`
                    <tr>
                      <td><div style="display:flex;align-items:center;gap:8px"><img src="${esc(it.image)}" onerror="this.src=''" style="width:36px;height:36px;object-fit:cover;border-radius:6px"> ${esc(it.name)}</div></td>
                      <td style="text-align:right;white-space:nowrap">$${fmt(it.price)} / ${esc(it.unit)}</td>
                      <td style="text-align:center">${it.quantity} ${esc(it.unit)}</td>
                      <td style="text-align:right;white-space:nowrap">$${fmt(it.price*it.quantity)} COP</td>
                    </tr>`).join('')}
                  </tbody>
                </table>
              </div>
            </div>
            <div class="card" style="padding:20px">
              <h4 style="margin-bottom:12px">Estado de Entrega</h4>
              <hr>
              <div class="form-group" style="margin:16px 0">
                <label class="form-label">Cambiar Estado</label>
                <select class="select" onchange="updateDelivery('${order.id}',this.value)">
                  <option value="pending" ${(order.deliveryStatus||'pending')==='pending'?'selected':''}>📦 Pendiente</option>
                  <option value="preparing" ${order.deliveryStatus==='preparing'?'selected':''}>📦 Preparando</option>
                  <option value="in_transit" ${order.deliveryStatus==='in_transit'?'selected':''}>🚚 En Camino</option>
                  <option value="delivered" ${order.deliveryStatus==='delivered'?'selected':''}>✅ Entregado</option>
                </select>
              </div>
              <hr>
              <h4 style="margin:12px 0 10px">Información del Comprador</h4>
              <div class="text-sm text-muted" style="margin-bottom:4px">Empresa</div>
              <div class="text-sm" style="margin-bottom:8px">${esc(order.buyerInfo.companyName)}</div>
              <div class="text-sm text-muted" style="margin-bottom:4px">Contacto</div>
              <div class="text-sm" style="margin-bottom:8px">${esc(order.buyerInfo.contactName)}</div>
              <div class="text-sm text-muted" style="margin-bottom:4px">Email</div>
              <div class="text-sm">${esc(order.buyerInfo.email)}</div>
              ${order.buyerInfo.phone ? `<div class="text-sm text-muted" style="margin:8px 0 4px">Teléfono</div><div class="text-sm">${esc(order.buyerInfo.phone)}</div>` : ''}
            </div>
          </div>
          <style>.fo-grid{@media(max-width:768px){grid-template-columns:1fr!important;}}</style>
        </div>
      </div>`;
    }).join('')}
</div>`;
}

function updateDelivery(orderId, status) {
  const labels = { pending:'Pendiente', preparing:'Preparando Pedido', in_transit:'En Camino', delivered:'Entregado' };
  State.orders = State.orders.map(o => o.id===orderId ? {...o, deliveryStatus:status} : o);
  toast(`Estado actualizado: ${labels[status]}`);
}

// ─── DISTRIBUTOR VIEW ─────────────────────────────
function renderDistributorView() {
  const { products, searchTerm, categoryFilter, organicFilter } = State;
  const cats = ['Todas', ...new Set(products.map(p=>p.category))];
  const filtered = products.filter(p => {
    const matchSearch = !searchTerm || p.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      p.farmer.toLowerCase().includes(searchTerm.toLowerCase()) ||
      p.location.toLowerCase().includes(searchTerm.toLowerCase());
    const matchCat    = categoryFilter==='Todas' || p.category===categoryFilter;
    const matchOrg    = !organicFilter || p.organic;
    return matchSearch && matchCat && matchOrg;
  });

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header"><h2>Catálogo de Productos Agrícolas</h2></div>
  <div class="filter-bar">
    <div class="filter-row">
      <div class="form-group" style="flex:2">
        <label class="form-label">${icon('search',14)} Buscar</label>
        <input class="input" id="search-input" placeholder="Buscar por nombre, productor o ubicación..." value="${esc(searchTerm)}" oninput="updateSearch(this.value)">
      </div>
      <div class="form-group" style="flex:1">
        <label class="form-label">Categoría</label>
        <select class="select" onchange="updateCategory(this.value)">
          ${cats.map(c=>`<option ${c===categoryFilter?'selected':''}>${c}</option>`).join('')}
        </select>
      </div>
      <div class="form-group" style="flex:0;justify-content:flex-end;padding-top:24px">
        <span class="chip chip-filter ${organicFilter?'active':''}" onclick="toggleOrganic()" style="cursor:pointer;padding:8px 16px">
          ${icon('sprout',14)} Solo Orgánicos
        </span>
      </div>
    </div>
  </div>
  <p class="text-muted" style="margin-bottom:20px">${filtered.length} producto${filtered.length!==1?'s':''} disponible${filtered.length!==1?'s':''}</p>
  ${filtered.length===0 ? `<div class="empty-state"><div class="empty-icon">🔍</div><h3>No se encontraron productos</h3><p>Intenta ajustar los filtros de búsqueda</p></div>` :
    `<div class="grid-3">${filtered.map(p=>productCardHtml(p,true)).join('')}</div>`}
</div>`;
}

function productCardHtml(p, showBtn) {
  return `
<div class="product-card">
  <img src="${esc(p.image)}" alt="${esc(p.name)}" onerror="this.src=''">
  <div class="pc-body">
    <div class="pc-chips">
      <span class="chip chip-primary">${esc(p.category)}</span>
      ${p.organic ? `<span class="chip chip-green">${icon('sprout',12)} Orgánico</span>` : ''}
    </div>
    <div class="pc-name">${esc(p.name)}</div>
    <div class="pc-farmer">Productor: ${esc(p.farmer)}</div>
    <div class="pc-location">📍 ${esc(p.location)}</div>
    <div class="pc-phone">${icon('phone',12)} ${esc(p.phone)}</div>
    <div class="pc-footer">
      <div class="pc-price">$${fmt(p.price)} COP / ${esc(p.unit)}</div>
      <div class="pc-stock">Disponible: ${p.stock} ${esc(p.unit)}</div>
      ${showBtn ? `<button class="btn btn-primary w-full btn-sm" onclick="addToCart('${p.id}')" ${p.stock===0?'disabled':''}>
        ${icon('cart',16)} ${p.stock===0?'Agotado':'Agregar al Carrito'}
      </button>` : ''}
    </div>
  </div>
</div>`;
}

function updateSearch(v) { State.searchTerm = v; renderDistributorView(); }
function updateCategory(v) { State.categoryFilter = v; renderDistributorView(); }
function toggleOrganic() { State.organicFilter = !State.organicFilter; renderDistributorView(); }

function addToCart(id) {
  const product = State.products.find(p=>p.id===id);
  if (!product) return;
  const existing = State.cart.find(i=>i.id===id);
  if (existing) {
    if (existing.quantity+1 > product.stock) { toast('Stock insuficiente','','error'); return; }
    State.cart = State.cart.map(i=>i.id===id ? {...i, quantity:i.quantity+1} : i);
    toast('Cantidad actualizada en el carrito');
  } else {
    State.cart.push({...product, quantity:1});
    toast('Producto agregado al carrito', product.name);
  }
  // update tab badge
  const tabs = document.querySelectorAll('.tab-btn');
  if (tabs[1]) {
    const count = State.cart.reduce((s,i)=>s+i.quantity,0);
    tabs[1].innerHTML = `${icon('cart',18)} Carrito ${count>0?`<span class="tab-badge">${count}</span>`:''}`;
  }
}

// ─── CART VIEW ────────────────────────────────────
function renderCartView() {
  const { cart } = State;
  const subtotal = cart.reduce((s,i)=>s+(i.price*i.quantity),0);
  const tax   = subtotal*0.19;
  const total = subtotal+tax;

  if (cart.length===0) {
    $('main-content').innerHTML = `
<div class="container-md">
  <div class="empty-state" style="padding:80px 24px">
    <div class="empty-icon">🛒</div>
    <h3>Tu carrito está vacío</h3>
    <p>Explora el catálogo y agrega productos frescos de productores locales</p>
    <button class="btn btn-primary" style="margin-top:20px" onclick="switchTab(0)">Ver Catálogo</button>
  </div>
</div>`; return;
  }

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header"><h2>Carrito de Compras</h2></div>
  <div style="display:grid;grid-template-columns:1fr 340px;gap:28px;align-items:start">
    <div>
      <div class="card">
        ${cart.map(item=>`
        <div class="cart-item">
          <img src="${esc(item.image)}" alt="${esc(item.name)}" onerror="this.src=''">
          <div class="cart-item-info">
            <div class="cart-item-name">${esc(item.name)}</div>
            <div class="cart-item-meta">Productor: ${esc(item.farmer)}</div>
            <div class="cart-item-meta">📍 ${esc(item.location)}</div>
            <div class="cart-item-meta">${icon('phone',12)} ${esc(item.phone)}</div>
            <div class="cart-item-price">$${fmt(item.price)} COP / ${esc(item.unit)}</div>
            <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:10px">
              <div class="qty-control">
                <button class="qty-btn" onclick="changeQty('${item.id}',-1)" ${item.quantity<=1?'disabled':''}>−</button>
                <input type="number" class="" value="${item.quantity}" min="1" max="${item.stock}" 
                  style="width:64px;text-align:center;padding:6px 8px;border:1.5px solid var(--border);border-radius:8px;background:var(--input-bg)"
                  onchange="setQty('${item.id}',this.value)">
                <button class="qty-btn" onclick="changeQty('${item.id}',1)" ${item.quantity>=item.stock?'disabled':''}>+</button>
                <span class="text-muted text-xs">${esc(item.unit)}</span>
              </div>
              <div style="display:flex;align-items:center;gap:12px">
                <strong style="font-size:1.05rem">$${fmt(item.price*item.quantity)} COP</strong>
                <button class="btn btn-icon btn-ghost" style="color:var(--destructive)" onclick="removeFromCart('${item.id}')">${icon('trash',18)}</button>
              </div>
            </div>
          </div>
        </div>`).join('')}
      </div>
    </div>
    <div>
      <div class="card" style="margin-bottom:20px">
        <div class="card-body">
          <h3 style="margin-bottom:16px">Información del Comprador</h3>
          <div class="form-group" style="margin-bottom:12px">
            <label class="form-label">Centro de Distribución *</label>
            <input class="input" id="buyer-company" placeholder="Ej. Distribuidora Orgánica del Valle">
          </div>
          <div class="form-group" style="margin-bottom:12px">
            <label class="form-label">Nombre de Contacto *</label>
            <input class="input" id="buyer-contact" placeholder="Nombre completo">
          </div>
          <div class="form-group" style="margin-bottom:12px">
            <label class="form-label">Email *</label>
            <input class="input" id="buyer-email" type="email" placeholder="correo@ejemplo.com">
          </div>
          <div class="form-group">
            <label class="form-label">Teléfono</label>
            <input class="input" id="buyer-phone" placeholder="+57 310 123 4567">
          </div>
        </div>
      </div>
      <div class="order-summary">
        <h3 style="margin-bottom:16px">Resumen del Pedido</h3>
        <div class="summary-row"><span>Subtotal:</span><span>$${fmt(subtotal)} COP</span></div>
        <div class="summary-row"><span>IVA (19%):</span><span>$${fmt(Math.round(tax))} COP</span></div>
        <div class="summary-row summary-total"><span>Total:</span><span>$${fmt(Math.round(total))} COP</span></div>
        <button class="btn btn-primary btn-lg w-full" style="margin-top:16px" onclick="checkout()">
          ${icon('credit',18)} Finalizar Pedido
        </button>
        <div class="alert alert-info" style="margin-top:12px;font-size:0.78rem">ℹ️ Los productos se reservarán por 24 horas</div>
      </div>
    </div>
  </div>
</div>`;
}

function changeQty(id, delta) {
  const item = State.cart.find(i=>i.id===id);
  if (!item) return;
  const newQty = item.quantity + delta;
  if (newQty <= 0) { removeFromCart(id); return; }
  const prod = State.products.find(p=>p.id===id);
  if (prod && newQty > prod.stock) { toast('Stock insuficiente','','error'); return; }
  State.cart = State.cart.map(i=>i.id===id ? {...i, quantity:newQty} : i);
  renderCartView();
}

function setQty(id, val) {
  const n = parseFloat(val);
  if (isNaN(n)||n<=0) { removeFromCart(id); return; }
  const prod = State.products.find(p=>p.id===id);
  if (prod && n > prod.stock) { toast('Stock insuficiente','','error'); return; }
  State.cart = State.cart.map(i=>i.id===id ? {...i, quantity:n} : i);
}

function removeFromCart(id) {
  State.cart = State.cart.filter(i=>i.id!==id);
  toast('Producto eliminado del carrito','','info');
  renderCartView();
}

function checkout() {
  const company = $('buyer-company')?.value.trim();
  const contact = $('buyer-contact')?.value.trim();
  const email   = $('buyer-email')?.value.trim();
  const phone   = $('buyer-phone')?.value.trim();
  if (!company||!contact||!email) { toast('Completa la información del comprador','','error'); return; }
  if (State.cart.length===0) return;

  const subtotal = State.cart.reduce((s,i)=>s+(i.price*i.quantity),0);
  const tax   = Math.round(subtotal*0.19);
  const total = subtotal+tax;
  const orderNum = 'ORD-'+Date.now().toString().slice(-6);

  const order = {
    id: uid(),
    orderNumber: orderNum,
    date: new Date().toISOString(),
    items: State.cart.map(i=>({id:i.id,name:i.name,farmer:i.farmer,location:i.location,phone:i.phone,price:i.price,unit:i.unit,quantity:i.quantity,image:i.image})),
    subtotal, tax, total,
    buyerInfo: { companyName:company, contactName:contact, email, phone },
    status: 'pending',
    deliveryStatus: 'pending',
  };

  // Reduce stock
  State.products = State.products.map(p => {
    const ci = State.cart.find(i=>i.id===p.id);
    return ci ? {...p, stock:p.stock-ci.quantity} : p;
  });

  State.orders.unshift(order);
  State.cart = [];
  toast(`¡Pedido realizado exitosamente!`, `Pedido #${orderNum} registrado`);
  switchTab(2);
}

// ─── ORDER HISTORY ────────────────────────────────
function renderOrderHistory() {
  const { orders, user } = State;
  const totalSpent   = orders.reduce((s,o)=>s+o.total,0);
  const completed    = orders.filter(o=>o.status==='completed').length;
  const pending      = orders.filter(o=>o.status==='pending').length;

  const statusChipO = (s) => {
    const map = { pending:'chip-orange', processing:'chip-blue', completed:'chip-green', cancelled:'chip-red' };
    const labels = { pending:'Pendiente', processing:'En Proceso', completed:'Completado', cancelled:'Cancelado' };
    return `<span class="chip ${map[s]||'chip-gray'}">${labels[s]||s}</span>`;
  };
  const deliveryChip = (s) => {
    const map = { pending:'chip-gray', preparing:'chip-blue', in_transit:'chip-orange', delivered:'chip-green' };
    const labels = { pending:'Recibido', preparing:'Preparando', in_transit:'En Camino', delivered:'Entregado' };
    return `<span class="chip ${map[s]||'chip-gray'}">${labels[s]||s}</span>`;
  };

  $('main-content').innerHTML = `
<div class="container">
  <div class="page-header"><h2>Historial de Pedidos — ${esc(user.username)}</h2></div>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div><div class="stat-label">Total Pedidos</div><div class="stat-value">${orders.length}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('package',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Total Gastado</div><div class="stat-value" style="font-size:1.2rem">$${fmt(Math.round(totalSpent))}</div></div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">${icon('dollar',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Completados</div><div class="stat-value" style="color:var(--primary-light)">${completed}</div></div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">${icon('check',24)}</div>
    </div>
    <div class="stat-card">
      <div><div class="stat-label">Pendientes</div><div class="stat-value" style="color:var(--warning)">${pending}</div></div>
      <div class="stat-icon" style="background:#ffedd5;color:#c2410c">${icon('package',24)}</div>
    </div>
  </div>

  ${orders.length===0 ? `
    <div class="card"><div class="empty-state">
      <div class="empty-icon">📋</div>
      <h3>No hay pedidos registrados</h3>
      <p>Realiza tu primera compra y aparecerá aquí</p>
    </div></div>` :
    orders.map(order=>`
    <div class="accordion" id="oh-${order.id}">
      <div class="accordion-header" onclick="toggleAccordion('oh-${order.id}')">
        <div style="display:flex;align-items:center;gap:20px;flex:1;flex-wrap:wrap">
          <div>
            <div class="font-semibold">Pedido #${esc(order.orderNumber)}</div>
            <div class="text-muted text-xs">${new Date(order.date).toLocaleDateString('es-CO',{year:'numeric',month:'long',day:'numeric',hour:'2-digit',minute:'2-digit'})}</div>
          </div>
          <div style="display:flex;gap:6px">${statusChipO(order.status)} ${order.deliveryStatus?deliveryChip(order.deliveryStatus):''}</div>
        </div>
        <div style="text-align:right;margin-right:8px;white-space:nowrap">
          <div class="text-xs text-muted">Total</div>
          <div class="font-semibold text-primary">$${fmt(Math.round(order.total))} COP</div>
        </div>
        <span class="accordion-chevron">${icon('chevron',18)}</span>
      </div>
      <div class="accordion-body">
        <div style="display:grid;grid-template-columns:1fr 280px;gap:24px">
          <div>
            <h4 style="margin-bottom:12px">Productos del Pedido</h4>
            <div class="table-wrapper">
              <table>
                <thead><tr><th>Producto</th><th>Productor</th><th>Ubicación</th><th>Contacto</th><th style="text-align:right">Precio</th><th style="text-align:center">Cantidad</th><th style="text-align:right">Subtotal</th></tr></thead>
                <tbody>
                  ${order.items.map(it=>`
                  <tr>
                    <td><div style="display:flex;align-items:center;gap:8px"><img src="${esc(it.image)}" onerror="this.src=''" style="width:36px;height:36px;object-fit:cover;border-radius:6px"> ${esc(it.name)}</div></td>
                    <td class="text-sm">${esc(it.farmer)}</td>
                    <td class="text-xs">${icon('mappin',12)} ${esc(it.location)}</td>
                    <td class="text-xs">${icon('phone',12)} ${esc(it.phone)}</td>
                    <td style="text-align:right;white-space:nowrap">$${fmt(it.price)} / ${esc(it.unit)}</td>
                    <td style="text-align:center">${it.quantity} ${esc(it.unit)}</td>
                    <td style="text-align:right;white-space:nowrap">$${fmt(it.price*it.quantity)} COP</td>
                  </tr>`).join('')}
                </tbody>
              </table>
            </div>
          </div>
          <div class="card" style="padding:20px">
            <h4 style="margin-bottom:12px">Información del Pedido</h4>
            <hr>
            <div class="text-sm text-muted" style="margin:10px 0 3px">Empresa</div>
            <div class="text-sm">${esc(order.buyerInfo.companyName)}</div>
            <div class="text-sm text-muted" style="margin:8px 0 3px">Contacto</div>
            <div class="text-sm">${esc(order.buyerInfo.contactName)}</div>
            <div class="text-sm text-muted" style="margin:8px 0 3px">Email</div>
            <div class="text-sm">${esc(order.buyerInfo.email)}</div>
            ${order.buyerInfo.phone?`<div class="text-sm text-muted" style="margin:8px 0 3px">Teléfono</div><div class="text-sm">${esc(order.buyerInfo.phone)}</div>`:''}
            <hr style="margin:14px 0">
            <div style="display:flex;justify-content:space-between;font-size:0.85rem;margin-bottom:4px"><span>Subtotal:</span><span>$${fmt(order.subtotal)} COP</span></div>
            <div style="display:flex;justify-content:space-between;font-size:0.85rem;margin-bottom:8px"><span>IVA (19%):</span><span>$${fmt(Math.round(order.tax))} COP</span></div>
            <hr style="margin:8px 0">
            <div style="display:flex;justify-content:space-between;font-weight:700;color:var(--primary)"><span>Total:</span><span>$${fmt(Math.round(order.total))} COP</span></div>
          </div>
        </div>
      </div>
    </div>`).join('')}
</div>`;
}

// ─── Accordion ────────────────────────────────────
function toggleAccordion(id) {
  const el = $(id);
  if (!el) return;
  el.classList.toggle('open');
}

// ─── Init ─────────────────────────────────────────
function init() {
  State.products = JSON.parse(JSON.stringify(INITIAL_PRODUCTS));
  State.accounts = JSON.parse(JSON.stringify(INITIAL_ACCOUNTS));
  render();
}

window.addEventListener('DOMContentLoaded', init);

// Expose globals needed by inline handlers
Object.assign(window, {
  selectType, handleLogin, handleLogout, switchTab,
  openCreateAccount, toggleFarmerFields, saveAccount, deleteAccount, toggleAccount,
  renderAdminPanel, addStock, openEditProduct, saveProduct, deleteProduct,
  renderFarmerPOS, submitFarmerProduct, updateDelivery,
  renderDistributorView, updateSearch, updateCategory, toggleOrganic, addToCart,
  changeQty, setQty, removeFromCart, checkout,
  toggleAccordion, openModal, closeModal,
  applyDeliveryStatus: () => {},
});
