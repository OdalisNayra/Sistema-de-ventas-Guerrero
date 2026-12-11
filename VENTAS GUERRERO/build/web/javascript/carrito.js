// ===============================
// Carrito de compras (frontend)
// ===============================
console.log('[Carrito] carrito.js cargado');

const Cart = {
  items: [],
  totalItems: 0,
  totalAmount: 0,

  findItemIndex(sku) {
    return this.items.findIndex(it => it.sku === sku);
  },

  addItem(product) {
    const sku = product.sku;
    if (!sku) {
      console.warn('[Cart.addItem] Producto sin SKU:', product);
      return;
    }

    const name  = product.name || '';
    const price = Number(product.price ?? 0) || 0;

    const idx = this.findItemIndex(sku);
    if (idx >= 0) {
      this.items[idx].qty += 1;
    } else {
      this.items.push({ sku, name, price, qty: 1 });
    }

    this.recalculate();
  },

  setQty(sku, newQty) {
    const idx = this.findItemIndex(sku);
    if (idx === -1) return;
    if (newQty <= 0) this.items.splice(idx, 1);
    else this.items[idx].qty = newQty;
    this.recalculate();
  },

  removeItem(sku) {
    const idx = this.findItemIndex(sku);
    if (idx === -1) return;
    this.items.splice(idx, 1);
    this.recalculate();
  },

  recalculate() {
    let totalItems = 0;
    let totalAmount = 0;
    this.items.forEach(it => {
      totalItems  += it.qty;
      totalAmount += it.qty * it.price;
    });
    this.totalItems  = totalItems;
    this.totalAmount = totalAmount;

    this.save();
    this.renderCartBadge();
  },

  renderCartBadge() {
    const badge = document.getElementById('miniCartCount');
    if (!badge) return;
    badge.textContent = this.totalItems;
  },

  save() {
    try {
      localStorage.setItem('guerrero_cart', JSON.stringify(this.items));
    } catch (e) {
      console.warn('[Cart.save] No se pudo guardar el carrito', e);
    }
  },

  load() {
    try {
      const raw = localStorage.getItem('guerrero_cart');
      console.log('[Cart.load] raw =', raw);
      this.items = raw ? JSON.parse(raw) : [];
    } catch (e) {
      console.warn('[Cart.load] No se pudo cargar el carrito', e);
      this.items = [];
    }

    let totalItems = 0;
    let totalAmount = 0;
    this.items.forEach(it => {
      totalItems  += it.qty;
      totalAmount += it.qty * it.price;
    });
    this.totalItems  = totalItems;
    this.totalAmount = totalAmount;

    this.renderCartBadge();
  },

  clear() {
    this.items = [];
    this.totalItems = 0;
    this.totalAmount = 0;
    this.save();
    this.renderCartBadge();
  },

  toPayload() {
    return {
      items: this.items.map(it => ({
        sku:   it.sku,
        name:  it.name,
        price: it.price,
        qty:   it.qty
      })),
      total: this.totalAmount // luego lo sobreescribimos con Pago.totalFinal
    };
  }
};

window.Cart = Cart;

// ===============================
// Estado de pago (método + total final)
// ===============================
const Pago = {
  metodo: 'EFECTIVO', // EFECTIVO / TARJETA
  totalFinal: 0,      // total con o sin recargo
  modal: null
};
window.Pago = Pago;

// ===============================
// CAPTURAR CLIC EN "AGREGAR" (funciona con data-id y data-sku)
// ===============================
document.addEventListener('click', (ev) => {
  const btn = ev.target.closest(
    '.btn-add-cart, .btn-agregar, button[data-id], button[data-sku]'
  );
  if (!btn) return;

  const card = btn.closest('.card');

  // 1) Sacar identificadores del botón o de la card
  let sku   = btn.dataset.sku || btn.getAttribute('data-sku') || '';
  let idRaw = btn.dataset.id  || btn.getAttribute('data-id')  || '';

  let name  = btn.dataset.name || '';
  let price = Number(btn.dataset.price || 0) || 0;

  // 2) Si tenemos Catalog, convertir id interno -> SKU real de BD
  if (window.ALL_PRODUCTS && (!sku || !name || !price)) {
    const prod = window.ALL_PRODUCTS.find(p =>
      p.sku === sku || p.id === idRaw
    );
    if (prod) {
      if (!sku)   sku   = prod.sku;
      if (!name)  name  = prod.name;
      if (!price) price = Number(prod.priceNow || 0);
    }
  }

  // 3) Si aún faltan datos, sacar del DOM (como la vez que sí funcionaba)
  if (!name && card) {
    const h6 = card.querySelector('h6');
    name = h6 ? h6.textContent.trim() : 'Producto';
  }

  if (!price && card) {
    const priceEl = card.querySelector('.fw-bold.fs-5, .precio, .price');
    if (priceEl) {
      const txt = priceEl.textContent.replace(/[^\d.,]/g, '').replace(',', '.');
      price = parseFloat(txt) || 0;
    }
  }

  if (!sku) {
    console.warn('[Agregar] No se pudo determinar SKU para el producto', { idRaw, name, price });
    return;
  }

  const product = { sku, name, price };
  console.log('[Agregar] Producto final para carrito:', product);

  Cart.addItem(product);

  if (typeof snack === 'function') {
    snack(`Se agregó: ${name}`);
  }
});

// ===============================
// Tabla del carrito en carrito.html
// ===============================
function renderCartTable() {
  const tbody      = document.getElementById('cartBody');
  const boxEmpty   = document.getElementById('cartEmpty');
  const boxContent = document.getElementById('cartContent');
  const lblTotal   = document.getElementById('cartTotal');

  if (!tbody || !boxEmpty || !boxContent || !lblTotal) return;

  if (!Cart.items.length) {
    boxEmpty.classList.remove('d-none');
    boxContent.classList.add('d-none');
    lblTotal.textContent = 'S/ 0.00';
    tbody.innerHTML = '';
    return;
  }

  boxEmpty.classList.add('d-none');
  boxContent.classList.remove('d-none');

  tbody.innerHTML = Cart.items.map(it => `
    <tr data-sku="${it.sku}">
      <td>
        <div class="fw-semibold">${it.name}</div>
        <div class="text-muted small">SKU: ${it.sku}</div>
      </td>
      <td class="text-center">
        <div class="btn-group btn-group-sm" role="group">
          <button type="button" class="btn btn-outline-secondary btn-cart-minus">-</button>
          <span class="px-2">${it.qty}</span>
          <button type="button" class="btn btn-outline-secondary btn-cart-plus">+</button>
        </div>
      </td>
      <td class="text-end">S/ ${it.price.toFixed(2)}</td>
      <td class="text-end">S/ ${(it.price * it.qty).toFixed(2)}</td>
      <td class="text-end">
        <button type="button" class="btn btn-sm btn-outline-danger btn-cart-remove">
          <i class="bi bi-trash"></i>
        </button>
      </td>
    </tr>
  `).join('');

  lblTotal.textContent = 'S/ ' + Cart.totalAmount.toFixed(2);
}

// Eventos +, -, eliminar
function setupCartTableEvents() {
  document.addEventListener('click', (ev) => {
    const minus  = ev.target.closest('.btn-cart-minus');
    const plus   = ev.target.closest('.btn-cart-plus');
    const remove = ev.target.closest('.btn-cart-remove');
    if (!minus && !plus && !remove) return;

    const row = ev.target.closest('tr[data-sku]');
    if (!row) return;
    const sku = row.getAttribute('data-sku');

    const item = Cart.items.find(it => it.sku === sku);
    if (!item) return;

    if (minus)      Cart.setQty(sku, item.qty - 1);
    else if (plus)  Cart.setQty(sku, item.qty + 1);
    else if (remove)Cart.removeItem(sku);

    renderCartTable();
  });
}

// ===============================
// Modal de pago + checkout
// ===============================

// Abre el modal de pago al hacer clic en "Continuar con la compra"
function setupCheckoutButton() {
  const btn = document.getElementById('btnCheckout');
  if (!btn) return;

  btn.addEventListener('click', () => {
    if (!Cart.items.length) {
      alert('Tu carrito está vacío.');
      return;
    }

    const base = Cart.totalAmount;
    Pago.metodo = 'EFECTIVO';
    Pago.totalFinal = base;

    const lblBase  = document.getElementById('mpTotalBase');
    const lblFinal = document.getElementById('mpTotalFinal');
    const rbEf     = document.getElementById('mpEfectivo');
    const rbTar    = document.getElementById('mpTarjeta');

    if (lblBase)  lblBase.textContent  = 'S/ ' + base.toFixed(2);
    if (lblFinal) lblFinal.textContent = 'S/ ' + base.toFixed(2);
    if (rbEf)  rbEf.checked  = true;
    if (rbTar) rbTar.checked = false;

    // Inicializar modal Bootstrap si aún no se hizo
    if (!Pago.modal && window.bootstrap) {
      const el = document.getElementById('modalPago');
      if (el) {
        Pago.modal = new bootstrap.Modal(el);
      }
    }

    if (Pago.modal) {
      Pago.modal.show();
    } else {
      // Fallback por si no cargó Bootstrap: confirm simple
      if (confirm('¿Pagar con TARJETA (+5%)? Aceptar = tarjeta, Cancelar = efectivo')) {
        Pago.metodo = 'TARJETA';
        Pago.totalFinal = base * 1.05;
      } else {
        Pago.metodo = 'EFECTIVO';
        Pago.totalFinal = base;
      }
      procesarPago();
    }
  });
}

// Configura los radios del modal y el botón Confirmar
function setupPaymentModal() {
  const rbEf  = document.getElementById('mpEfectivo');
  const rbTar = document.getElementById('mpTarjeta');
  const lblFinal = document.getElementById('mpTotalFinal');

  if (!rbEf && !rbTar) return; // por si no estamos en carrito.html completo

  function recalc() {
    const base = Cart.totalAmount;
    Pago.metodo = (rbTar && rbTar.checked) ? 'TARJETA' : 'EFECTIVO';

    let total = base;
    if (Pago.metodo === 'TARJETA') {
      total = base * 1.05; // +5% recargo
    }
    Pago.totalFinal = total;
    if (lblFinal) lblFinal.textContent = 'S/ ' + total.toFixed(2);
  }

  if (rbEf)  rbEf.addEventListener('change', recalc);
  if (rbTar) rbTar.addEventListener('change', recalc);

  const btnConfirm = document.getElementById('mpConfirmar');
  if (btnConfirm) {
    btnConfirm.addEventListener('click', async () => {
      if (Pago.modal) Pago.modal.hide();
      await procesarPago();
    });
  }
}

// Lógica final de pago: llama al servlet, guarda la venta y redirige a boleta
async function procesarPago() {
  if (!Cart.items.length) {
    alert('Tu carrito está vacío.');
    return;
  }

  const baseSinRecargo = Cart.totalAmount; // total original del carrito
  const payload = Cart.toPayload();
  payload.total = Pago.totalFinal;      // total con recargo si es tarjeta
  payload.metodoPago = Pago.metodo;    // EFECTIVO / TARJETA

  console.log('[Checkout] Payload:', payload);

  try {
    const res = await fetch('ventas', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'X-Requested-With': 'XMLHttpRequest'
      },
      body: JSON.stringify(payload),
      credentials: 'same-origin'
    });

    let data = {};
    try { data = await res.json(); } catch {}

    if (res.ok && data.ok) {
      // Guardar datos de la venta antes de vaciar el carrito
      const copyItems = JSON.parse(JSON.stringify(Cart.items));
      const ventaInfo = {
        numVenta: data.numVenta || data.id || null,
        metodoPago: Pago.metodo,
        total: Pago.totalFinal,
        base: baseSinRecargo,
        fecha: new Date().toISOString(),
        items: copyItems
      };
      localStorage.setItem('guerrero_last_sale', JSON.stringify(ventaInfo));

      alert(`Venta registrada correctamente. N°: ${ventaInfo.numVenta || ''}`);
      Cart.clear();
      renderCartTable();

      // Ir a la boleta
      window.location.href = 'boleta.html';
    } else {
      alert(data.error || 'No se pudo registrar la venta.');
    }
  } catch (err) {
    console.error('[Checkout] Error en fetch:', err);
    alert('Error de red al registrar la venta.');
  }
}

// ===============================
// Inicialización
// ===============================
document.addEventListener('DOMContentLoaded', () => {
  Cart.load();  // carga desde localStorage y actualiza miniCartCount

  // Si estamos en carrito.html, pinta la tabla y eventos
  if (document.getElementById('cartBody')) {
    renderCartTable();
    setupCartTableEvents();
    setupCheckoutButton();
    setupPaymentModal();
  }
});





