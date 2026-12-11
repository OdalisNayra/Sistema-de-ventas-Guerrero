/***** Configuración *****/
const API_BASE = "";        // mismo dominio/puerto
const USE_MOCKS = false;    // true para probar sin backend

/***** Utilitarios DOM y formatos *****/
const $  = (s,ctx=document)=>ctx.querySelector(s);
const $$ = (s,ctx=document)=>Array.from(ctx.querySelectorAll(s));
const id = s => document.getElementById(s);
const snack = msg => { const s=id('snack'); s.textContent=msg; s.classList.add('show'); setTimeout(()=>s.classList.remove('show'),2000); };
const esc = s => String(s??'').replace(/[&<>"']/g,m=>({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;' }[m]));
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
    body: data ? JSON.stringify(data) : undefined
  });
  if(!r.ok) throw new Error(`${method} ${path} -> ${r.status}`);
  return r.json();
}
async function apiDelete(path){
  if(USE_MOCKS) return mockSend(path, 'DELETE');
  const r = await fetch(apiUrl(path), {method:'DELETE', credentials:'same-origin'});
  if(!r.ok) throw new Error(`DELETE ${path} -> ${r.status}`);
  return r.json();
}

/***** Estado en memoria *****/
const store = { roles: [] };

let uModal;               // instancia del modal bootstrap
let editingId = null;     // IDUsuario en edición (o null si es crear)

/***** Inicio *****/
document.addEventListener('DOMContentLoaded', async () => {
  id('btnBuscar').onclick       = () => listar(1);
  id('btnRefrescar').onclick    = () => listar();
  id('btnNuevoUsuario').onclick = () => abrirModalCrear();

  uModal = new bootstrap.Modal(document.getElementById('modalUsuario'));
  id('formUsuario').addEventListener('submit', onSubmitUsuario);

  try{
    await cargarRoles();  // llena filtro y modal
    await listar();
  }catch(e){
    console.error(e);
    snack('Error inicializando usuarios');
  }
});

/***** Cargar combos *****/
async function cargarRoles(){
  const res = await apiGet('/api/roles');
  store.roles = (res.data || res) ?? [];

  // Filtro por rol (simple)
  id('rolId').innerHTML =
    '<option value="">Todos los roles</option>' +
    store.roles.map(r=>`<option value="${r.Id}">${esc(r.Nombre)}</option>`).join('');

  // Select múltiple del modal
  id('Roles').innerHTML = store.roles.map(r=>`<option value="${r.Id}">${esc(r.Nombre)}</option>`).join('');
}

/***** Listado *****/
async function listar(page=1){
  const q   = id('q').value.trim();
  const rol = id('rolId').value;
  const est = id('estado').value;

  const qs = new URLSearchParams({ q, rolId: rol, estado: est, pagina: page, tamano: 50 }).toString();
  const res = await apiGet('/api/usuarios?'+qs);
  const items = res.data || [];

  const tbody = id('tblUsuarios').querySelector('tbody');
  tbody.innerHTML = '';
  items.forEach(u => tbody.appendChild(rowView(u)));
}

/***** Render fila (modo lectura) – ÚNICA DEFINICIÓN *****/
function rowView(u){
  const tr = document.createElement('tr');
  tr.dataset.id = u.IDUsuario;

  tr.innerHTML = `
    <td>${esc(u.NombreUsuario || '')}</td>
    <td>${esc(u.Email || '')}</td>
    <td>${esc((u.Roles || []).map(r=>r.Nombre).join(', '))}</td>
    <td class="text-center">
      <input type="checkbox" class="chk-view" ${u.Estado ? 'checked' : ''} tabindex="-1" aria-readonly="true">
    </td>
    <td class="text-nowrap">
      <button type="button" class="btn btn-outline-primary" data-edit>Editar</button>
      <button type="button" class="btn btn-outline-danger"  data-del>Eliminar</button>
    </td>
  `;
  // Abrir modal de edición (funciona siempre)
  $('[data-edit]', tr).onclick = () => abrirModalEditar(u.IDUsuario);
  $('[data-del]',  tr).onclick = () => eliminarUsuario(u.IDUsuario);
  return tr;
}

function nombreRoles(roles){
  if(!roles || !roles.length) return '';
  return roles.map(r=>r.Nombre).join(', ');
}

/***** Modal: Crear/Editar *****/
function limpiarForm(){
  id('IDUsuario').value = '';
  id('NombreUsuario').value = '';
  id('Email').value = '';
  id('Estado').value = '1';
  id('Password').value = '';
  // deseleccionar roles
  Array.from(id('Roles').options).forEach(o => o.selected = false);
  // validaciones visuales
  id('formUsuario').classList.remove('was-validated');
}

function setRolesSeleccionados(roles){
  const sel = id('Roles');
  const ids = (roles||[]).map(r=>String(r.Id));
  Array.from(sel.options).forEach(o => o.selected = ids.includes(String(o.value)));
}

function abrirModalCrear(){
  editingId = null;
  limpiarForm();
  id('tituloModal').textContent = 'Nuevo usuario';
  // Password requerido al crear
  id('Password').required = true;
  uModal.show();
}

async function abrirModalEditar(idUsuario){
  try{
    const u = await apiGet(`/api/usuarios/${idUsuario}`);
    editingId = u.IDUsuario;
    limpiarForm();
    id('tituloModal').textContent = 'Editar usuario';

    id('IDUsuario').value = u.IDUsuario;
    id('NombreUsuario').value = u.NombreUsuario || '';
    id('Email').value = u.Email || '';
    id('Estado').value = u.Estado ? '1' : '0';
    setRolesSeleccionados(u.Roles || []);

    // Password opcional en edición
    id('Password').required = false;
    uModal.show();
  }catch(err){
    console.error(err);
    snack('No se pudo cargar el usuario');
  }
}

/***** Submit modal *****/
async function onSubmitUsuario(e){
  e.preventDefault();

  const form = id('formUsuario');
  form.classList.add('was-validated');

  const payload = tomarDatosForm();
  if(!validarPayload(payload)) return;

  try{
    if(editingId){
      await apiSend(`/api/usuarios/${editingId}`, 'PUT', payload);
      snack('Usuario actualizado');
    }else{
      await apiSend('/api/usuarios', 'POST', payload);
      snack('Usuario creado');
    }
    uModal.hide();
    await listar();
  }catch(err){
    console.error(err);
    snack('Error guardando usuario');
  }
}

function tomarDatosForm(){
  const selectedRoles = Array.from(id('Roles').selectedOptions).map(o => Number(o.value));
  const data = {
    NombreUsuario: id('NombreUsuario').value.trim(),
    Email: id('Email').value.trim() || null,
    Estado: id('Estado').value === '1',
    RolesIds: selectedRoles
  };
  const pwd = id('Password').value;
  if(pwd) data.Password = pwd;
  return data;
}

function validarPayload(d){
  if(!d.NombreUsuario){ snack('El usuario es obligatorio'); return false; }
  if(d.Email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(d.Email)){ snack('Correo no válido'); return false; }
  if(!Array.isArray(d.RolesIds) || d.RolesIds.length === 0){ snack('Selecciona al menos un rol'); return false; }
  // Password obligatorio solo al crear
  if(!editingId && !d.Password){ snack('La contraseña es obligatoria al crear'); return false; }
  if(d.Password && String(d.Password).length < 6){ snack('La contraseña debe tener al menos 6 caracteres'); return false; }
  return true;
}

/***** Eliminar *****/
async function eliminarUsuario(idUsuario){
  if(!confirm('¿Eliminar este usuario?')) return;
  try{
    await apiDelete('/api/usuarios/'+idUsuario);
    snack('Usuario eliminado');
    await listar();
  }catch(err){
    console.error(err);
    snack('No se pudo eliminar');
  }
}

/***** MOCKS (opcionales) *****/
function _starts(p, s){ return p.startsWith(s) || p.startsWith('/'+s); }

const MOCK = {
  roles: [
    { Id: 1, Nombre: 'ADMIN' },
    { Id: 2, Nombre: 'OPERARIO' },
    { Id: 3, Nombre: 'VENTAS' }
  ],
  usuarios: [
    {
      IDUsuario: 1, NombreUsuario: 'admin', Email: 'admin@tienda.com',
      Estado: true, Roles: [{Id:1,Nombre:'ADMIN'}]
    },
    {
      IDUsuario: 2, NombreUsuario: 'operario', Email: 'operario@tienda.com',
      Estado: true, Roles: [{Id:2,Nombre:'OPERARIO'}]
    }
  ],
  _seq: 2
};

async function mockGet(path){
  // roles
  if(path==='api/roles' || path==='/api/roles'){
    return { data: JSON.parse(JSON.stringify(MOCK.roles)) };
  }
  // lista
  if(_starts(path,'api/usuarios?')){
    const url = new URL('http://x/'+path.replace(/^\//,''));
    const q   = url.searchParams.get('q')?.toLowerCase() || '';
    const rol = url.searchParams.get('rolId') || '';
    const est = url.searchParams.get('estado') || '';

    let arr = JSON.parse(JSON.stringify(MOCK.usuarios));
    if(q){
      arr = arr.filter(u =>
        (u.NombreUsuario||'').toLowerCase().includes(q) ||
        (u.Email||'').toLowerCase().includes(q) ||
        (u.Roles||[]).some(r => (r.Nombre||'').toLowerCase().includes(q))
      );
    }
    if(rol){
      arr = arr.filter(u => (u.Roles||[]).some(r => String(r.Id)===String(rol)));
    }
    if(est!==''){
      const be = est==='1';
      arr = arr.filter(u => !!u.Estado === be);
    }
    return { data: arr };
  }
  // detalle
  if(_starts(path,'api/usuarios/')){
    const id = Number(path.split('/').pop());
    const u = MOCK.usuarios.find(x=>x.IDUsuario===id);
    return JSON.parse(JSON.stringify(u));
  }
  return {};
}

async function mockSend(path, method, body){
  if((path==='api/usuarios' || path==='/api/usuarios') && method==='POST'){
    const id = ++MOCK._seq;
    const nuevo = {
      IDUsuario: id,
      NombreUsuario: body.NombreUsuario,
      Email: body.Email,
      Estado: !!body.Estado,
      Roles: (body.RolesIds||[]).map(rid => {
        const r = MOCK.roles.find(x=>x.Id===rid); return r? {Id:r.Id, Nombre:r.Nombre}:null;
      }).filter(Boolean)
    };
    MOCK.usuarios.push(nuevo);
    return { ok:true, id };
  }

  if(_starts(path,'api/usuarios/') && method==='PUT'){
    const id = Number(path.split('/').pop());
    const i = MOCK.usuarios.findIndex(u=>u.IDUsuario===id);
    if(i>=0){
      const u = MOCK.usuarios[i];
      u.NombreUsuario = body.NombreUsuario ?? u.NombreUsuario;
      u.Email         = (body.Email===null ? null : (body.Email ?? u.Email));
      u.Estado        = (typeof body.Estado==='boolean') ? body.Estado : u.Estado;
      if(Array.isArray(body.RolesIds)){
        u.Roles = body.RolesIds.map(rid => {
          const r = MOCK.roles.find(x=>x.Id===rid); return r? {Id:r.Id, Nombre:r.Nombre}:null;
        }).filter(Boolean);
      }
    }
    return { ok:true };
  }

  if(_starts(path,'api/usuarios/') && method==='DELETE'){
    const id = Number(path.split('/').pop());
    const i = MOCK.usuarios.findIndex(u=>u.IDUsuario===id);
    if(i>=0) MOCK.usuarios.splice(i,1);
    return { ok:true };
  }

  return { ok:true };
}


