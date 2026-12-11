package capaNegocio;

import capaDatos.UsuariosDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Capa de negocio alineada al front usuarios.js y al UsuariosDAO actualizado.
 * - Roles por Id (RolesIds)
 * - Listado con filtros (q, rolId, estado)
 * - Detalle con Roles:[{Id,Nombre}]
 * - Crear/Actualizar con password opcional en edición
 * 
 * Se mantienen métodos de compatibilidad para llamadas antiguas.
 */
public class UsuariosNegocio {

    private final UsuariosDAO dao = new UsuariosDAO();

    /* =========================
     *       NUEVOS MÉTODOS
     * ========================= */

    /** Catálogo de roles -> { data: [ {Id,Nombre}, ... ] } */
    public Map<String, Object> listarRoles() {
        return dao.listarRoles();
    }

    /** Listado con filtros -> { data: [ {IDUsuario, NombreUsuario, Email, Estado, Roles:[{Id,Nombre}]} ] } */
    public Map<String, Object> listarConRoles(String q, Integer rolId, String estado, int pagina, int tamano) {
        return dao.listarConRoles(q, rolId, estado, pagina, tamano);
    }

    /** Detalle de un usuario -> {IDUsuario, NombreUsuario, Email, Estado, Roles:[{Id,Nombre}]} */
    public Map<String, Object> detalleConRoles(int id) {
        return dao.detalleConRoles(id);
    }

    /**
     * Crear usuario con RolesIds.
     * @param nombreUsuario requerido (único)
     * @param email puede ser null
     * @param estado true/false
     * @param passwordPlano requerido (mín. 6)
     * @param rolesIds requerido (>=1)
     * @return id generado
     */
    public int crear(String nombreUsuario, String email, boolean estado,
                     String passwordPlano, List<Integer> rolesIds) throws SQLException {
        if (nombreUsuario == null || nombreUsuario.isBlank())
            throw new IllegalArgumentException("NombreUsuario requerido");
        if (passwordPlano == null || passwordPlano.length() < 6)
            throw new IllegalArgumentException("Password inválido (mín. 6)");
        if (rolesIds == null || rolesIds.isEmpty())
            throw new IllegalArgumentException("Debe seleccionar al menos un rol");

        String hash = PasswordUtil.hash(passwordPlano);
        int id = dao.insertar(nombreUsuario, hash, email, estado);
        dao.reemplazarRolesIds(id, rolesIds);
        return id;
    }

    /**
     * Actualizar datos básicos; password es opcional; rolesIds reemplaza asignaciones si viene.
     * Cualquier campo puede ser null para "no cambiar".
     */
    public void actualizar(int id, String nombreUsuario, String email, Boolean estado,
                           String passwordOpcional, List<Integer> rolesIds) throws SQLException {
        // Datos básicos (incluye NombreUsuario con COALESCE)
        dao.actualizarDatos(id, nombreUsuario, email, estado);

        // Password si llega
        if (passwordOpcional != null && !passwordOpcional.isBlank()) {
            if (passwordOpcional.length() < 6)
                throw new IllegalArgumentException("Password inválido (mín. 6)");
            dao.actualizarPassword(id, PasswordUtil.hash(passwordOpcional));
        }

        // Roles si llegan (reemplazo completo)
        if (rolesIds != null) {
            dao.reemplazarRolesIds(id, rolesIds);
        }
    }

    /** Eliminar usuario (borra en UsuarioRol y luego en Usuarios). */
    public void eliminar(int id) throws SQLException {
        dao.eliminar(id);
    }

    /* ==================================
     *     MÉTODOS DE COMPATIBILIDAD
     *  (para no romper llamadas viejas)
     * ================================== */

    // Página: {data, totalRows, totalPages, page} (versión antigua)
    public Map<String, Object> listar(String q, int page, int size) {
        return dao.listarPaginado(q, page, size);
    }

    // Crear con roles por NOMBRE (convierte a Ids y reusa crear nuevo)
    public void crear(capaEntidad.Usuario u, String passwordInicial, String[] rolesNombres) throws Exception {
        if (u.getNombreUsuario() == null || u.getNombreUsuario().isBlank())
            throw new IllegalArgumentException("Nombre de usuario requerido");
        // Convertimos roles-nombre -> roles-Id usando el catálogo
        var cat = dao.listarRoles(); // {data:[{Id,Nombre}]}
        List<Integer> rolesIds = new ArrayList<>();
        if (rolesNombres != null) {
            for (String rn : rolesNombres) {
                if (rn == null) continue;
                for (var it : (List<Map<String, Object>>) cat.get("data")) {
                    String nombre = String.valueOf(it.get("Nombre"));
                    if (rn.equalsIgnoreCase(nombre)) {
                        rolesIds.add((Integer) it.get("Id"));
                    }
                }
            }
        }
        if (rolesIds.isEmpty())
            throw new IllegalArgumentException("Debe seleccionar al menos un rol");

        crear(u.getNombreUsuario(), u.getEmail(), true, passwordInicial, rolesIds);
    }

    // Actualizar antigua firma (email, activo, roles por NOMBRE)
    public void actualizar(int id, String email, boolean activo, String[] rolesNombres) throws Exception {
        // Convertir nombres -> ids
        var cat = dao.listarRoles();
        List<Integer> rolesIds = new ArrayList<>();
        if (rolesNombres != null) {
            for (String rn : rolesNombres) {
                if (rn == null) continue;
                for (var it : (List<Map<String, Object>>) cat.get("data")) {
                    String nombre = String.valueOf(it.get("Nombre"));
                    if (rn.equalsIgnoreCase(nombre)) {
                        rolesIds.add((Integer) it.get("Id"));
                    }
                }
            }
        }
        // Usa el nuevo método (sin cambiar nombreUsuario ni password)
        actualizar(id, null, email, activo, null, rolesIds);
    }

    public void resetPassword(int id, String nueva) throws Exception {
        if (nueva == null || nueva.length() < 6)
            throw new IllegalArgumentException("Password inválido (mín. 6)");
        dao.actualizarPassword(id, PasswordUtil.hash(nueva));
    }
}

