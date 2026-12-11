// ===============================
//  Lógica de UI / Catálogo (Guerrero)
// ===============================
(() => {
  // --------- Helpers / refs DOM ----------
  const $ = id => document.getElementById(id);
  const grid        = $('grid');
  const badgeCount  = $('miniCartCount');
  const countProd   = $('countProd');
  const orderSelect = $('orderBy');
  const btnPromociones = $('btnPromociones');
  let cartCount = Number(badgeCount?.textContent || 0);
  let currentProducts = window.ALL_PRODUCTS || [];

  const money = n => 'S/ ' + Number(n).toFixed(2);
  const offFromPrices = (now, old) => (old && old > now)
      ? `-${Math.round((1 - now/old) * 100)}%` : null;

  // --------- Pintado del grid ----------
  function renderGrid(arr = currentProducts) {
    if (!grid) return;
    currentProducts = arr;

    const activeBtn = document.querySelector('[data-cols].active');
    const n = activeBtn ? Number(activeBtn.dataset.cols) : 3;
    const colClass = 'col-12 col-sm-6 ' + (
      n === 3 ? 'col-lg-4 col-xl-4 col-xxl-4' :
      n === 4 ? 'col-lg-3 col-xl-3 col-xxl-3' :
                'col-lg-2 col-xl-2 col-xxl-2'
    );

    grid.innerHTML = arr.map(p => {
  const off = p.off || offFromPrices(p.priceNow, p.priceOld);
  return `
    <div class="product-col ${colClass}">
      <div class="card h-100 shadow-sm position-relative hover-lift">
        ${off ? `<span class="badge bg-danger position-absolute m-2 top-0 end-0">${off}</span>` : ''}
        <div class="ratio ratio-1x1">
          <img src="${p.img}" alt="${p.name}"
               class="w-100 h-100 object-fit-contain p-3"
               loading="lazy"
               onerror="this.onerror=null;this.src='imagenes/placeholder.png';">
        </div>
        <div class="card-body d-flex flex-column">
          <small class="text-muted">${p.brand} · <span class="small-muted">${p.category || ''}</span></small>
          <h6 class="mt-1 mb-2">${p.name}</h6>
          <div class="mt-auto">
            <div class="d-flex align-items-baseline gap-2">
              <span class="fw-bold fs-5">${money(p.priceNow)}</span>
              ${p.priceOld ? `<del class="text-muted small">${money(p.priceOld)}</del>` : ''}
            </div>
            <button class="btn btn-success w-100 btn-add-cart mt-2" data-sku="${p.sku}" data-name="${p.name}" data-price="${p.priceNow}">
            <i class="bi bi-cart-plus me-1"></i> Agregar
            </button>
          </div>
        </div>
      </div>
    </div>
  `;
      }).join('');

    if (countProd) countProd.textContent = String(arr.length);
  }
  
  // --------- Mostrar promociones ----------
let promoMode = false;

btnPromociones?.addEventListener('click', () => {
  promoMode = !promoMode;

  if (promoMode) {
    // Productos que tienen un precio anterior mayor al precio actual
    const promociones = (window.ALL_PRODUCTS || []).filter(p =>
      p.priceOld && Number(p.priceOld) > Number(p.priceNow)
    );

    renderGrid(promociones);

    const crumb = $('currentCat');
    if (crumb) crumb.textContent = 'Promociones';

    btnPromociones.classList.remove('btn-danger');
    btnPromociones.classList.add('btn-outline-danger');
    btnPromociones.innerHTML =
      '<i class="bi bi-arrow-left me-1"></i> Ver todos';

  } else {
    btnPromociones.classList.remove('btn-outline-danger');
    btnPromociones.classList.add('btn-danger');
    btnPromociones.innerHTML =
      '<i class="bi bi-tag-fill me-1"></i> Promociones';

    applyCategory('*');
  }
});

  // --------- Ordenar ----------
  orderSelect?.addEventListener('change', (e) => {
    const v = e.target.value;
    let arr = [...currentProducts];
    if (v === 'priceAsc')       arr.sort((a,b)=>a.priceNow - b.priceNow);
    else if (v === 'priceDesc') arr.sort((a,b)=>b.priceNow - a.priceNow);
    else if (v === 'nameAsc')   arr.sort((a,b)=>a.name.localeCompare(b.name));
    renderGrid(arr);
  });

  // --------- Carrito (demo) ----------
  //grid?.addEventListener('click', (e) => {
 // const btn = e.target.closest('button[data-id]');
 //  if (!btn) return;
 //  cartCount++;
 // if (badgeCount) badgeCount.textContent = String(cartCount);
 // TODO: persistir en localStorage / backend
 //});

  // --------- Cambiar columnas ----------
  document.querySelectorAll('[data-cols]').forEach(b => {
    b.addEventListener('click', () => {
      document.querySelectorAll('[data-cols]').forEach(x => x.classList.remove('active'));
      b.classList.add('active');
      renderGrid(currentProducts);
    });
  });

  // ===== Medidas dinámicas del header/subnav + autohide por scroll =====
function updateHeightsVars(){
  const root = document.documentElement;
  const header = document.getElementById('headerMain');
  const subnav = document.getElementById('subnav');
  if (header) root.style.setProperty('--header-h', header.offsetHeight + 'px');
  if (subnav) root.style.setProperty('--subnav-h', subnav.offsetHeight + 'px');
}

let lastY = 0;
function handleScrollForSubnav(){
  const y = window.scrollY || window.pageYOffset || 0;

  // Añade una clase general cuando hay algo de scroll (para sombra, etc.)
  document.body.classList.toggle('scrolled', y > 10);

  // Autohide: si bajamos y ya pasamos un poco, ocultar. Si subimos, mostrar.
  if (y > lastY && y > 120) {
    document.body.classList.add('subnav-hidden');
  } else if (y < lastY - 5) {
    document.body.classList.remove('subnav-hidden');
  }
  lastY = y;
}

// Recalcular alturas y activar autohide
window.addEventListener('load', () => {
  updateHeightsVars();
  handleScrollForSubnav();
});
window.addEventListener('resize', updateHeightsVars);
window.addEventListener('scroll', handleScrollForSubnav);

// Cuando se abre el offcanvas de categorías, garantizamos que el subnav esté visible
document.addEventListener('shown.bs.offcanvas', (e)=>{
  if (e.target && e.target.id === 'offcanvasCategorias') {
    document.body.classList.remove('subnav-hidden');
  }
});

  /* ====== CATEGORÍAS EN OFFCANVAS + FILTRO EN MISMA PÁGINA ====== */
  function applyCategory(cat, pushToURL = true) {
    const label = (!cat || cat === '*') ? 'Todos' : cat;

    const arr = (window.getProductsByCategory)
      ? window.getProductsByCategory(cat || '*')
      : (window.ALL_PRODUCTS || []);

    const crumb = $('currentCat');
    if (crumb) crumb.textContent = label;
    if (countProd) countProd.textContent = String(arr.length);
    document.body.setAttribute('data-cat', label);

    renderGrid(arr);

    const off = $('offcanvasCategorias');
    if (off) bootstrap.Offcanvas.getOrCreateInstance(off)?.hide();

    if (pushToURL) {
      const p = new URLSearchParams(location.search);
      if (!cat || cat === '*') p.delete('cat'); else p.set('cat', cat);
      history.replaceState({}, '', `${location.pathname}?${p.toString()}`);
    }

    document.querySelectorAll('#listCategorias .list-group-item').forEach(li => {
      li.classList.toggle('active', li.getAttribute('data-cat') === cat);
    });

    grid?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  document.addEventListener('DOMContentLoaded', () => {
    if (typeof window.renderCategoriasList === 'function') {
      window.renderCategoriasList('listCategorias');
    }

    $('listCategorias')?.addEventListener('click', (e) => {
      const li = e.target.closest('.list-group-item');
      if (!li) return;
      applyCategory(li.getAttribute('data-cat'));
    });

    const params = new URLSearchParams(location.search);
    applyCategory(params.get('cat') || '*', false);
  });

  // Exponer por si lo quieres usar desde consola
  window.applyCategory = applyCategory;
  window.renderGrid = renderGrid;
})();




// ===== Alturas reales de header/subnav (para sticky/autohide) =====
function updateHeightsVars(){
  const root = document.documentElement;
  const header = document.getElementById('headerMain');
  const subnav = document.getElementById('subnav');
  if (header) root.style.setProperty('--header-h', header.offsetHeight + 'px');
  if (subnav) root.style.setProperty('--subnav-h', subnav.offsetHeight + 'px');
}
let lastY = 0;
function handleScrollForSubnav(){
  const y = window.scrollY || 0;
  document.body.classList.toggle('scrolled', y > 10);
  if (y > lastY && y > 120) document.body.classList.add('subnav-hidden');
  else if (y < lastY - 5)   document.body.classList.remove('subnav-hidden');
  lastY = y;
}
window.addEventListener('load',  () => { updateHeightsVars(); handleScrollForSubnav(); });
window.addEventListener('resize', updateHeightsVars);
window.addEventListener('scroll', handleScrollForSubnav);

// Garantiza subnav visible al abrir categorías en móvil
document.addEventListener('shown.bs.offcanvas', (e)=>{
  if (e.target && e.target.id === 'offcanvasCategorias') {
    document.body.classList.remove('subnav-hidden');
  }
});