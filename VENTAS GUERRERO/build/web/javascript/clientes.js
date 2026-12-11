/***** Config: base dinámica según el contexto del WAR *****/
// Si tu app está en http://localhost:8080/VENTAS_GUERRERO/... -> API_BASE = "/VENTAS_GUERRERO"
const API_BASE = (() => {
  const p = window.location.pathname;              // p.ej. "/VENTAS_GUERRERO/clientes.html"
  const m = p.match(/^\/([^\/]+)\//);              // [" /VENTAS_GUERRERO/ ", "VENTAS_GUERRERO"]
  return m ? `/${m[1]}` : "";                      // "" si está desplegado en raíz
})();

/***** Helpers *****/
const $  = (s,ctx=document)=>ctx.querySelector(s);
const id = s => document.getElementById(s);
const esc = s => String(s??"").replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;','\'':'&#39;'}[m]));
const snack = msg => { const s=id('snack'); if(!s) return; s.textContent=msg; s.classList.add('show'); setTimeout(()=>s.classList.remove('show'),1800); };

/* fetch helpers con detalle de error (status + body) */
async function apiGet(p){
  const r = await fetch(API_BASE+p);
  const t = await r.text();
  let j; try{ j = t ? JSON.parse(t) : null; }catch{ j=null; }
  if(!r.ok){
    const err = new Error(`GET ${API_BASE+p} -> ${r.status}`);
    err.status = r.status; err.body = j || t;
    throw err;
  }
  return j;
}
async function apiSend(p,m,b){
  const r = await fetch(API_BASE+p,{method:m,headers:{'Content-Type':'application/json'},body:JSON.stringify(b)});
  const t = await r.text();
  let j; try{ j = t ? JSON.parse(t) : null; }catch{ j=null; }
  if(!r.ok){
    const err = new Error(`${m} ${API_BASE+p} -> ${r.status}`);
    err.status = r.status; err.body = j || t;
    throw err;
  }
  return j;
}

/* Extrae arrays desde {data} | {items} | array */
const pickArray = obj => Array.isArray(obj) ? obj : (obj?.data || obj?.items || []);

/* Toma el primer campo existente (case flexible) */
const get = (o, ...names) => names.reduce((v,n)=> v??o?.[n], undefined);

/***** Estado *****/
const store = { tipodocs: [] };
let combosCargados = false;

/***** Inicio *****/
document.addEventListener('DOMContentLoaded', async ()=>{
  id('btnBuscar')?.addEventListener('click', ()=> listar(1));
  id('btnRefrescar')?.addEventListener('click', ()=> listar());
  id('btnAgregarFila')?.addEventListener('click', agregarFilaVacia);
  id('q')?.addEventListener('keydown', e => { if(e.key==='Enter') listar(1); });

  try {
    await cargarCombos();   // primero combos
    await listar();         // luego listado
  } catch (e) {
    console.error(e);
    snack('Error inicializando Clientes');
  }
});

/***** Combos *****/
async function cargarCombos(){
  const td = await apiGet('/api/tipodocs');
  store.tipodocs = pickArray(td);

  // Filtro superior
  const sel = id('fTipoDoc');
  if (sel) {
    sel.innerHTML =
      '<option value="">Todos los tipos</option>' +
      store.tipodocs.map(t=>{
        const Id = get(t,'Id','id','ID');
        const Nombre = get(t,'Nombre','nombre','name') ?? '';
        const Codigo  = get(t,'Codigo','codigo','code') ?? '';
        return `<option value="${Id}">${esc(Nombre)} (${esc(Codigo)})</option>`;
      }).join('');
  }

  combosCargados = true;
}

/***** Listado *****/
async function listar(page=1){
  try{
    const q  = (id('q')?.value || '').trim();
    const td = id('fTipoDoc')?.value || '';
    const est= id('fEstado')?.value || '';

    const qs = new URLSearchParams({ q, tipoDocId: td, page, size: 50 });
    if (est!=='') qs.set('activo', est);

    const res = await apiGet('/api/clientes?'+qs.toString());
    const items = pickArray(res);

    const tbody = id('tblClientes').querySelector('tbody');
    tbody.innerHTML = '';
    if (!items.length){
      const tr = document.createElement('tr');
      tr.innerHTML = `<td colspan="9" class="text-center">Sin resultados</td>`;
      tbody.appendChild(tr);
      return;
    }
    items.forEach(c => tbody.appendChild(rowView(c)));
  }catch(e){
    console.error(e);
    snack(msgFromError(e,'No se pudo listar clientes'));
  }
}

/***** Fila: modo lectura *****/
function rowView(c){
  const IDCliente = get(c,'IDCliente','idCliente','IdCliente','id');
  const TipoDocId = get(c,'TipoDocId','tipoDocId','tipoDoc','TipoDoc');
  const NroDoc    = get(c,'NroDoc','nroDoc','numeroDocumento','numDoc');
  const Nombre    = get(c,'Nombre','nombre');
  const Apellido  = get(c,'Apellido','apellido');
  const Direccion = get(c,'Direccion','direccion');
  const Telefono  = get(c,'Telefono','telefono');
  const Email     = get(c,'Email','email','correo');
  const Estado    = !!get(c,'Estado','estado','activo');

  const tr = document.createElement('tr');
  tr.dataset.id = IDCliente;
  tr.innerHTML = `
    <td>${nombreTD(TipoDocId)}</td>
    <td>${esc(NroDoc||'')}</td>
    <td>${esc(Nombre||'')}</td>
    <td>${esc(Apellido||'')}</td>
    <td>${esc(Direccion||'')}</td>
    <td>${esc(Telefono||'')}</td>
    <td>${esc(Email||'')}</td>
    <td class="checkbox">
      <div class="form-check d-flex justify-content-center">
        <input class="form-check-input" type="checkbox" disabled ${Estado ? 'checked' : ''}>
      </div>
    </td>
    <td class="actions-cell">
      <button class="btn btn-outline-primary btn-sm me-1" data-edit>Editar</button>
      <button class="btn btn-outline-danger  btn-sm" data-del>Eliminar</button>
    </td>`;
  $('[data-edit]', tr).onclick = ()=> convertirAEdicion(tr, c);
  $('[data-del]',  tr).onclick = ()=> eliminarCliente(c);
  return tr;
}

/***** Modo edición *****/
async function convertirAEdicion(tr, c={}){
  if(!combosCargados){ try{ await cargarCombos(); }catch(e){ console.error(e); } } // por si dan click muy rápido

  const IDCliente = get(c,'IDCliente','idCliente','IdCliente','id');
  tr.innerHTML=''; tr.dataset.id = IDCliente || '';

  const TipoDocId = get(c,'TipoDocId','tipoDocId','tipoDoc','TipoDoc');
  tr.appendChild(tdSelect('TipoDocId', store.tipodocs, ['Id','id','ID'], d=>`${esc(get(d,'Nombre','nombre','name')||'')} (${esc(get(d,'Codigo','codigo','code')||'')})`, TipoDocId));
  tr.appendChild(tdInput('NroDoc',   get(c,'NroDoc','nroDoc','numeroDocumento','numDoc')));
  tr.appendChild(tdInput('Nombre',   get(c,'Nombre','nombre'), true));
  tr.appendChild(tdInput('Apellido', get(c,'Apellido','apellido')));
  tr.appendChild(tdInput('Direccion',get(c,'Direccion','direccion')));
  tr.appendChild(tdInput('Telefono', get(c,'Telefono','telefono')));
  tr.appendChild(tdInput('Email',    get(c,'Email','email','correo')));
  tr.appendChild(tdCheckbox('Estado', !!get(c,'Estado','estado','activo', true)));

  const tdAcc=document.createElement('td'); tdAcc.className='actions-cell';
  const bSave = btn('Guardar','primary'), bCancel = btn('Cancelar','secondary');
  bSave.onclick   = ()=> guardarFila(tr, !IDCliente);
  bCancel.onclick = ()=> IDCliente ? tr.replaceWith(rowView(c)) : tr.remove();
  tdAcc.append(bSave,' ',bCancel); tr.appendChild(tdAcc);
}

/***** Celdas utilitarias *****/
function tdInput(name, value='', required=false){
  const td = document.createElement('td');
  td.innerHTML = `<input class="form-control form-control-sm" ${required?'required':''} name="${name}" value="${esc(value||'')}" />`;
  return td;
}
function tdCheckbox(name, checked=true){
  const td = document.createElement('td'); td.className='checkbox';
  td.innerHTML = `<div class="form-check d-flex justify-content-center">
                    <input class="form-check-input" type="checkbox" name="${name}" ${checked?'checked':''}>
                  </div>`;
  return td;
}
function tdSelect(name, list, keys, labelFn, selected=null){
  const td = document.createElement('td');
  const getKey = it => (Array.isArray(keys)? (get(it, ...keys)) : it[keys]);
  const opts = ['<option value=""></option>']   // opción vacía para que no quede auto-seleccionado
    .concat(list.map(it=>`<option value="${getKey(it)}">${labelFn(it)}</option>`))
    .join('');
  td.innerHTML = `<select name="${name}" class="form-select form-select-sm">${opts}</select>`;
  const sel = $('select', td);
  if(selected!=null) sel.value = String(selected);
  return td;
}
function btn(text, variant){ const b=document.createElement('button'); b.className='btn btn-sm btn-outline-'+(variant||'secondary'); b.textContent=text; return b; }

/***** Validaciones de documento *****/
function getTipoDocById(idv){
  return store.tipodocs.find(x=> String(get(x,'Id','id','ID')) === String(idv) );
}
function validarDocumento(tipoDocId, nroDoc){
  const td = getTipoDocById(tipoDocId);
  const codigo = (get(td,'Codigo','codigo','code') || '').toUpperCase();
  const doc = (nroDoc||'').trim();
  if(!doc) return 'El N° de documento es obligatorio';
  if(codigo === 'DNI' && !/^\d{8}$/.test(doc))  return 'El DNI debe tener 8 dígitos';
  if(codigo === 'RUC' && !/^\d{11}$/.test(doc)) return 'El RUC debe tener 11 dígitos';
  return null; // CE/PAS u otros: sin validación de longitud
}

/***** Guardar / Eliminar *****/
function tomar(tr){
  const g=n=>tr.querySelector(`[name="${n}"]`);
  return {
    // Mantengo PascalCase para compatibilidad con tu BD/DAO,
    // pero tu backend puede mapear a lowerCamelCase sin problemas.
    TipoDocId: g('TipoDocId') ? Number(g('TipoDocId').value) : null,
    NroDoc: (g('NroDoc').value||'').trim(),
    Nombre: (g('Nombre').value||'').trim(),
    Apellido: (g('Apellido').value||'').trim(),
    Direccion: (g('Direccion').value||'').trim(),
    Telefono: (g('Telefono').value||'').trim(),
    Email: (g('Email').value||'').trim(),
    Estado: g('Estado').checked
  };
}

function msgFromError(e, fallback='Ocurrió un error'){
  if(e?.body?.error) return String(e.body.error);
  if(typeof e?.body === 'string') return e.body;
  return fallback;
}

async function guardarFila(tr, isNew){
  const idCli = tr.dataset.id ? Number(tr.dataset.id) : null;
  const data = tomar(tr);

  // Validaciones básicas
  if(!data.Nombre){ snack('El nombre es obligatorio'); return; }
  if(!data.TipoDocId){ snack('Selecciona un tipo de documento'); return; }
  const docErr = validarDocumento(data.TipoDocId, data.NroDoc);
  if(docErr){ snack(docErr); return; }
  if(data.Email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.Email)){ snack('Email no válido'); return; }

  try{
    if(isNew){
      await apiSend('/api/clientes','POST', data);
      snack('Cliente creado');
    }else{
      await apiSend('/api/clientes/'+idCli,'PUT', data);
      snack('Cliente actualizado');
    }
    await listar();
  }catch(e){
    console.error(e);
    if(e.status===409) snack(msgFromError(e,'Documento ya registrado')); // duplicado único
    else snack(msgFromError(e,'No se pudo guardar el cliente'));
  }
}

async function eliminarCliente(c){
  const idCli = get(c,'IDCliente','idCliente','IdCliente','id');
  if(!confirm('¿Eliminar este cliente? (se marcará como inactivo)')) return;
  try{
    // Si tu backend prefiere DELETE, reemplaza por:
    // await fetch(API_BASE+'/api/clientes/'+idCli, { method:'DELETE' });
    await apiSend('/api/clientes/'+idCli,'PUT', {...c, Estado:false, estado:false, Activo:false, activo:false});
    snack('Cliente eliminado');
    await listar();
  }catch(e){
    console.error(e);
    snack(msgFromError(e,'No se pudo eliminar'));
  }
}

/***** Nueva fila *****/
async function agregarFilaVacia(){
  if(!combosCargados){ try{ await cargarCombos(); }catch(e){ console.error(e); } }
  const tbody = id('tblClientes').querySelector('tbody');
  const tr = document.createElement('tr');
  tbody.prepend(tr);
  convertirAEdicion(tr,{Estado:true, estado:true});
}

/***** Auxiliar *****/
function nombreTD(idv){
  const it = store.tipodocs.find(x=>String(get(x,'Id','id','ID'))===String(idv));
  if(!it) return '';
  const Nombre = get(it,'Nombre','nombre','name') ?? '';
  const Codigo  = get(it,'Codigo','codigo','code') ?? '';
  return `${Nombre} (${Codigo})`;
}
