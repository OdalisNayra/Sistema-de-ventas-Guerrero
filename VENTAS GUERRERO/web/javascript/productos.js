/***** Configuración *****/
const API_BASE = "";        // mismo dominio/puerto (Tomcat/GlassFish)
const USE_MOCKS = false;    // pon true para probar sin backend

/***** Utilitarios DOM y formatos *****/
const $  = (s,ctx=document)=>ctx.querySelector(s);
const $$ = (s,ctx=document)=>Array.from(ctx.querySelectorAll(s));
const id = s => document.getElementById(s);
const snack = msg => { const s=id('snack'); s.textContent=msg; s.classList.add('show'); setTimeout(()=>s.classList.remove('show'),2000); };
const esc = s => String(s??'').replace(/[&<>"']/g,m=>({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;' }[m]));
const num = v => Number(String(v??'').replace(',','.'))||0;
const to6 = n => Number(n||0).toFixed(6);

// Normaliza la URL para que 'api/...' y '/api/...' funcionen igual
const apiUrl = (path) => API_BASE + (path.startsWith('/') ? path.slice(1) : path);

/***** Cliente API *****/
async function apiGet(path){
  if(USE_MOCKS) return mockGet(path);
  const r = await fetch(apiUrl(path), { credentials:'same-origin' });
  if(!r.ok) throw new Error(`GET ${path} -> ${r.status}`);
  return r.json();
}
async function apiSend(path, method, data){
  if(USE_MOCKS) return mockSend(path, method, data);
  const r = await fetch(apiUrl(path), {
    method,
    headers:{'Content-Type':'application/json'},
    credentials:'same-origin',
    body: data != null ? JSON.stringify(data) : undefined
  });
  if(!r.ok) throw new Error(`${method} ${path} -> ${r.status}`);
  return r.json();
}
async function apiDelete(path){
  if(USE_MOCKS) return mockSend(path, 'DELETE');
  const r = await fetch(apiUrl(path), { method:'DELETE', credentials:'same-origin' });
  if(!r.ok) throw new Error(`DELETE ${path} -> ${r.status}`);
  return r.json();
}

/***** Estado en memoria *****/
const store = { categorias: [], unidades: [], impuestos: [], almacenes: [] };

// Globales para el modal
let siModal;
let pendingNewProduct = null;

/***** Inicio *****/
document.addEventListener('DOMContentLoaded', async () => {
  id('btnBuscar').onclick      = () => listar(1);
  id('btnRefrescar').onclick   = () => listar();
  id('btnAgregarFila').onclick = agregarFilaVacia;

  siModal = new bootstrap.Modal(document.getElementById('modalStockInicial'));

  // submit = crear CON stock inicial
  id('formStockInicial').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!pendingNewProduct) return;

    const almacenId = Number(id('siAlmacen').value);
    const cantidad  = num(id('siCantidad').value);
    const costo     = num(id('siCosto').value);

    if (!almacenId || cantidad <= 0 || costo < 0) { snack('Completa valores válidos'); return; }

    const body = { ...pendingNewProduct, __stockInicial: { almacenId, cantidad, costoUnitario: costo } };

    try{
      await apiSend('/api/productos', 'POST', body);
      snack('Producto creado con stock');
    }catch(err){
      console.error(err); snack('Error creando producto');
    }finally{
      siModal.hide(); pendingNewProduct = null; id('formStockInicial').reset(); await listar();
    }
  });

  // botón "Omitir" = crear SIN stock inicial
  id('btnSiOmitir').addEventListener('click', async () => {
    if (!pendingNewProduct) return;
    try{
      await apiSend('/api/productos', 'POST', pendingNewProduct);
      snack('Producto creado');
    }catch(err){
      console.error(err); snack('Error creando producto');
    }finally{
      pendingNewProduct = null; id('formStockInicial').reset(); await listar();
    }
  });

  try {
    await cargarCombos();
    await listar();
  } catch (e) {
    console.error(e);
    snack('Error inicializando productos');
  }
});

/***** Cargar combos *****/
async function cargarCombos(){
  const [cats, unis, imps, alms] = await Promise.all([
    apiGet('/api/categorias'),
    apiGet('/api/unidades'),
    apiGet('/api/impuestos'),
    apiGet('/api/almacenes')
  ]);
  store.categorias = cats.data || [];
  store.unidades   = unis.data || [];
  store.impuestos  = imps.data || [];
  store.almacenes  = alms.data || [];

  id('categoriaId').innerHTML =
    '<option value="">Todas las categorías</option>' +
    store.categorias.map(c=>`<option value="${c.IDCategoria}">${esc(c.NombreCategoria)}</option>`).join('');

  id('siAlmacen').innerHTML =
    store.almacenes.map(a=>`<option value="${a.Id}">${esc(a.Nombre)}</option>`).join('');
}

/***** Filas (10 celdas exactas, en orden) ******/
function rowView(p){
  const tr = document.createElement('tr');
  tr.dataset.id = p.IDProducto;

  tr.innerHTML = `
    <td>${esc(p.SKU||'')}</td>
    <td>${esc(p.Barcode||'')}</td>
    <td>${esc(p.Nombre||'')}</td>
    <td class="text-end">S/ ${(Number(p.PrecioUnitario||0)).toFixed(2)}</td>
    <td>${esc(nombreCategoria(p.IDCategoria))}</td>
    <td>${esc(nombreUnidad(p.UnidadBaseId))}</td>
    <td>${esc(nombreImpuesto(p.ImpuestoId))}</td>
    <td class="text-end">${to6(p.StockMinimo||0)}</td>
    <td class="text-end">${to6(p.StockActual||0)}</td>  <!-- 👈 NUEVA COLUMNA -->
    <td class="text-center">
      <div class="checkbox">
        <input type="checkbox" disabled ${p.Activo ? 'checked':''}>
      </div>
    </td>
    <td class="actions-cell">
      <button type="button" class="btn btn-outline-primary" data-edit>Editar</button>
      <button type="button" class="btn btn-outline-danger"  data-del>Eliminar</button>
    </td>
  `;

  // Handlers
  $('[data-edit]', tr).onclick = () => convertirAEdicion(tr, p);
  $('[data-del]',  tr).onclick = () => eliminarProducto(p.IDProducto);

  // Asegura 11 celdas (antes eran 10)
  while (tr.cells.length < 11) {
    const td = document.createElement('td');
    if (tr.cells.length === 10) td.className = 'actions-cell';
    tr.appendChild(td);
  }
  return tr;
}

// Convertir fila a modo edición (última = Acciones)
function convertirAEdicion(tr, p={}){
  const isNew = !p.IDProducto;
  tr.innerHTML = '';
  tr.dataset.id = p.IDProducto || '';

  // 1..8 columnas editables
  tr.appendChild(tdInput('SKU', p.SKU));
  tr.appendChild(tdInput('Barcode', p.Barcode));
  tr.appendChild(tdInput('Nombre', p.Nombre, true));
  tr.appendChild(tdNumber('PrecioUnitario', p.PrecioUnitario, 0.000001));
  tr.appendChild(tdSelect('IDCategoria', store.categorias, 'IDCategoria', 'NombreCategoria', p.IDCategoria));
  tr.appendChild(tdSelect('UnidadBaseId', store.unidades, 'Id', 'Nombre', p.UnidadBaseId));

  const tdImp = tdSelect('ImpuestoId', store.impuestos, 'Id', 'Nombre', p.ImpuestoId);
  tr.appendChild(tdImp);
  if (p.ImpuestoId == null && store.impuestos.length > 0) $('select', tdImp).value = String(store.impuestos[0].Id);

  tr.appendChild(tdNumber('StockMinimo', p.StockMinimo, 0.000001));

  // 9) StockActual solo lectura
  const tdStockAct = document.createElement('td');
  tdStockAct.className = 'text-end';
  tdStockAct.textContent = to6(p.StockActual || 0);
  tr.appendChild(tdStockAct);

  // 10) Activo (penúltima)
  tr.appendChild(tdCheckbox('Activo', p.Activo!==0));

  // 11) Acciones (última)
  const tdAcc = document.createElement('td');
  tdAcc.className = 'actions-cell';
  const bSave   = btn('Guardar','primary');
  const bCancel = btn('Cancelar');

  if(!isNew){
    bCancel.onclick = async ()=> {
      const fresh = await apiGet('/api/productos/'+p.IDProducto);
      const item  = fresh?.data ?? fresh;
      tr.replaceWith(rowView(item));
    };
  }else{
    bCancel.onclick = ()=> tr.remove();
  }
  bSave.onclick = () => guardarFila(tr, isNew);
  tdAcc.append(bSave, bCancel);
  tr.appendChild(tdAcc);

  // Asegura 11 TD
  while (tr.cells.length < 11) tr.appendChild(document.createElement('td'));
}

/***** Helpers de celdas *****/
function tdInput(name, value='', required=false){
  const td = document.createElement('td');
  td.innerHTML = `<input ${required?'required':''} name="${name}" value="${esc(value||'')}" />`;
  return td;
}
function tdNumber(name, value=0, step=0.01){
  const td = document.createElement('td');
  td.innerHTML = `<input type="number" step="${step}" min="0" name="${name}" value="${value??0}" />`;
  return td;
}
function tdCheckbox(name, checked=true){
  const td = document.createElement('td');
  td.innerHTML = `<div class="checkbox"><input type="checkbox" name="${name}" ${checked?'checked':''} /></div>`;
  return td;
}
function tdSelect(name, list, key, label, selected=null){
  const td = document.createElement('td');
  const opts = [`<option value=""></option>`].concat(
    list.map(it=>`<option value="${it[key]}">${esc(it[label])}</option>`)
  ).join('');
  td.innerHTML = `<select name="${name}">${opts}</select>`;
  const sel = $('select', td);
  if(selected!=null) sel.value = String(selected);
  return td;
}
function btn(text, cls){
  const b=document.createElement('button');
  b.type='button';
  b.className='btn'+(cls?' '+cls:'');
  b.textContent=text;
  return b;
}

function tomarDatosFila(tr){
  const g = n => tr.querySelector(`[name="${n}"]`);
  return {
    SKU: g('SKU').value.trim() || null,
    Barcode: g('Barcode').value.trim() || null,
    Nombre: g('Nombre').value.trim(),
    PrecioUnitario: num(g('PrecioUnitario').value),
    IDCategoria: g('IDCategoria').value? Number(g('IDCategoria').value) : null,
    UnidadBaseId: g('UnidadBaseId').value? Number(g('UnidadBaseId').value) : null,
    ImpuestoId: g('ImpuestoId').value? Number(g('ImpuestoId').value) : null,
    StockMinimo: num(g('StockMinimo').value || 0),
    Activo: g('Activo').checked
  };
}

/***** Acciones CRUD *****/
async function guardarFila(tr, isNew){
  const idProd = tr.dataset.id ? Number(tr.dataset.id) : null;
  const data = tomarDatosFila(tr);

  // Validaciones mínimas
  if (!data.Nombre){ snack('El nombre es obligatorio'); return; }
  if (data.PrecioUnitario < 0){ snack('El precio no puede ser negativo'); return; }
  if (data.ImpuestoId == null){ snack('Selecciona un impuesto'); return; }

  try {
    if (isNew) {
      // Si no hay almacenes cargados, crea sin stock inicial
      if (!store.almacenes || store.almacenes.length === 0) {
        await apiSend('/api/productos', 'POST', data);
        snack('Producto creado'); await listar(); return;
      }
      // Preparar y abrir el modal de Stock Inicial
      pendingNewProduct = data;
      id('siAlmacen').innerHTML = store.almacenes.map(a => `<option value="${a.Id}">${esc(a.Nombre)}</option>`).join('');
      id('siCantidad').value = '';
      id('siCosto').value = '';
      siModal.show();
      return; // el POST lo hace el submit del modal o el botón "Omitir"
    }

    // Edición (PUT)
    await apiSend(`/api/productos/${idProd}`, 'PUT', data);
    snack('Producto actualizado');
    const fresh = await apiGet(`/api/productos/${idProd}`);
    const item  = fresh?.data ?? fresh;
    tr.replaceWith(rowView(item));

  } catch (err) {
    console.error(err);
    snack('Error al guardar');
  }
}

async function eliminarProducto(idProd){
  if(!confirm('¿Eliminar este producto?')) return;
  try{
    await apiDelete('/api/productos/'+idProd);
    snack('Producto eliminado'); await listar();
  }catch(err){
    console.error(err); snack('No se pudo eliminar');
  }
}

function agregarFilaVacia(){
  const tbody = id('tblProductos').querySelector('tbody');
  const tr = document.createElement('tr');
  tbody.prepend(tr);
  convertirAEdicion(tr, {});
}

/***** Nombres auxiliares *****/
function nombreCategoria(id){
  const c = store.categorias.find(x=>String(x.IDCategoria)===String(id));
  return c? c.NombreCategoria : '';
}
function nombreUnidad(id){
  const u = store.unidades.find(x=>String(x.Id)===String(id));
  return u? u.Codigo : '';
}
function nombreImpuesto(id){
  const i = store.impuestos.find(x=>String(x.Id)===String(id));
  return i? i.Nombre : '';
}

/***** MOCKS (opcional) *****/
function _starts(p, s){ return p.startsWith(s) || p.startsWith('/'+s); }

async function mockGet(path){
  if(_starts(path,'api/productos?')){ return {data: MOCK.productos}; }
  if(_starts(path,'api/productos/')){
    const id = Number(path.split('/').pop());
    const item = MOCK.productos.find(p=>p.IDProducto===id);
    return JSON.parse(JSON.stringify(item));
  }
  if(path==='api/categorias' || path==='/api/categorias') return {data:MOCK.categorias};
  if(path==='api/unidades'   || path==='/api/unidades')   return {data:MOCK.unidades};
  if(path==='api/impuestos'  || path==='/api/impuestos')  return {data:MOCK.impuestos};
  if(path==='api/almacenes'  || path==='/api/almacenes')  return {data:MOCK.almacenes};
  return {};
}
async function mockSend(path, method, body){
  if(path==='api/productos' || path==='/api/productos'){
    if(method==='POST'){
      const id = ++MOCK._seq;
      MOCK.productos.push({...body, IDProducto:id});
      return {ok:true, id};
    }
  }
  if(_starts(path,'api/productos/') && method==='PUT'){
    const id = Number(path.split('/').pop());
    const i = MOCK.productos.findIndex(p=>p.IDProducto===id);
    if(i>=0) MOCK.productos[i] = {...MOCK.productos[i], ...body};
    return {ok:true};
  }
  if(_starts(path,'api/productos/') && method==='DELETE'){
    const id = Number(path.split('/').pop());
    const i = MOCK.productos.findIndex(p=>p.IDProducto===id);
    if(i>=0) MOCK.productos.splice(i,1);
    return {ok:true};
  }
  return {ok:true};
}

const MOCK = {
  _seq: 6,
  categorias:[{IDCategoria:1,NombreCategoria:'Abarrotes'},{IDCategoria:2,NombreCategoria:'Bebidas'}],
  unidades:[{Id:1,Codigo:'UND',Nombre:'Unidad'},{Id:3,Codigo:'LT',Nombre:'Litro'}],
  impuestos:[{Id:1,Nombre:'IGV',Tasa:0.18}],
  almacenes:[{Id:1,Nombre:'Almacén Principal'},{Id:2,Nombre:'Sede Central'}],
  productos:[
    {IDProducto:1,SKU:'ARZ750',Barcode:'7759876543210',Nombre:'Arroz COSTEÑO 750 g',PrecioUnitario:4.8,IDCategoria:1,UnidadBaseId:1,ImpuestoId:1,StockMinimo:2,Activo:1},
    {IDProducto:2,SKU:'COC15',Barcode:'7755556667778',Nombre:'Coca-Cola 1.5 L',PrecioUnitario:7.5,IDCategoria:2,UnidadBaseId:3,ImpuestoId:1,StockMinimo:2,Activo:1}
  ]
};

/***** Listado *****/
async function listar(page=1){
  const q   = id('q').value.trim();
  const cat = id('categoriaId').value;
  const est = id('estado').value;

  const qs = new URLSearchParams({ q, categoriaId:cat, activo:est, pagina:page, tamano:50 }).toString();
  const res = await apiGet('/api/productos?'+qs);
  const items = res.data || [];

  const tbody = id('tblProductos').querySelector('tbody');
  tbody.innerHTML = '';
  items.forEach(p => tbody.appendChild(rowView(p)));

  // Diagnóstico: asegura 10 columnas por fila
  [...tbody.rows].forEach((r,i)=>{
    if (r.cells.length !== 11) {
      console.warn(`Fila ${i+1} con ${r.cells.length} celdas (deben ser 11)`, r);
    }
  });
}


