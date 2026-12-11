// javascript/ventas.js
console.log('[Ventas] ventas.js cargado');

document.addEventListener('DOMContentLoaded', () => {
  const tbody          = document.querySelector('#tblVentas tbody');
  const txtFiltro      = document.getElementById('filtroTexto');
  const selMetodo      = document.getElementById('filtroMetodo');
  const btnRefrescar   = document.getElementById('btnRefrescarVentas');

  let TODAS_VENTAS = [];   // aquí se guardará lo que venga del backend

  // ==========================
  // Renderizar filas en la tabla
  // ==========================
  function render(lista) {
    if (!tbody) return;

    if (!lista.length) {
      tbody.innerHTML = `
        <tr>
          <td colspan="6" class="text-center text-muted py-3">
            No se encontraron ventas con los filtros actuales.
          </td>
        </tr>`;
      return;
    }

    tbody.innerHTML = lista.map(v => {
      const totalNum = Number(v.total) || 0;
      const fecha    = v.fecha || '';
      const cliente  = v.cliente || 'Cliente genérico';
      const metodo   = v.metodo || 'EFECTIVO';

      return `
        <tr>
          <td>VENTA N° ${v.id}</td>
          <td>${fecha}</td>
          <td>${cliente}</td>
          <td>${metodo}</td>
          <td class="text-end">${totalNum.toFixed(2)}</td>
          <td class="text-center">
            <a href="boleta.html?venta=${v.id}" class="btn btn-sm btn-outline-primary">
              Ver boleta
            </a>
          </td>
        </tr>
      `;
    }).join('');
  }

  // ==========================
  // Aplicar filtros de texto y método
  // ==========================
  function aplicarFiltros() {
    const q = (txtFiltro?.value || '').trim().toLowerCase();
    const m = selMetodo?.value || '';

    const filtrado = TODAS_VENTAS.filter(v => {
      const metodo = (v.metodo || '').toUpperCase();

      // filtro por método
      if (m && metodo !== m) return false;

      if (!q) return true;

      const idStr      = String(v.id || '');
      const clienteStr = (v.cliente || '').toLowerCase();
      const metodoStr  = (v.metodo || '').toLowerCase();

      return (
        idStr.includes(q) ||
        clienteStr.includes(q) ||
        metodoStr.includes(q)
      );
    });

    render(filtrado);
  }

  // ==========================
  // Cargar ventas desde el servlet
  // ==========================
  async function cargarVentas() {
    try {
      const res = await fetch('ventas', {
        method: 'GET',
        headers: {
          'Accept': 'application/json'
        }
      });

      const data = await res.json();
      console.log('[Ventas] respuesta backend:', data);

      if (!data.ok) {
        console.error('[Ventas] Backend devolvió error:', data.error);
        TODAS_VENTAS = data.data || [];
      } else {
        // El servlet envía { ok:true, data:[...] }
        TODAS_VENTAS = Array.isArray(data.data) ? data.data : [];
      }

      aplicarFiltros();
    } catch (err) {
      console.error('[Ventas] Error cargando ventas:', err);
      TODAS_VENTAS = [];
      render([]);
    }
  }

  // ==========================
  // Eventos de filtros
  // ==========================
  if (txtFiltro) {
    txtFiltro.addEventListener('input', () => {
      aplicarFiltros();
    });
  }

  if (selMetodo) {
    selMetodo.addEventListener('change', () => {
      aplicarFiltros();
    });
  }

  if (btnRefrescar) {
    btnRefrescar.addEventListener('click', () => {
      cargarVentas();   // refresca desde el backend
    });
  }

  // Si existe el objeto Cart, actualiza el badge (opcional)
  if (window.Cart && typeof Cart.load === 'function') {
    Cart.load();
  }

  // ==========================
  // Inicio: cargar ventas de la BD
  // ==========================
  cargarVentas();
});
