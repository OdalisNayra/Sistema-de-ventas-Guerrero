package capaEntidad;

import java.util.*;

/**
 * Entidad de Usuario compatible con el uso actual (roles por nombre)
 * y ampliada para soportar: Roles por Id y un detalle de roles para
 * serializar al front si lo necesitas.
 */
public class Usuario {

    private int idUsuario;
    private String nombreUsuario;
    private String hashPassword;
    private String email;
    private boolean estado; // true = activo

    /** Compatibilidad con lo ya usado (roles por NOMBRE) */
    private Set<String> roles = new HashSet<>();

    /** NUEVO: ids de rol del usuario (para editar/preseleccionar) */
    private Set<Integer> rolesIds = new HashSet<>();

    /**
     * NUEVO: detalle de roles para responder al front si serializas
     * directamente la entidad. Estructura: [{Id, Nombre}, ...]
     */
    private List<Map<String,Object>> rolesDetalle = new ArrayList<>();

    // ==== Getters/Setters base ====
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getHashPassword() { return hashPassword; }
    public void setHashPassword(String hashPassword) { this.hashPassword = hashPassword; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    // ==== Roles por nombre (compatibilidad) ====
    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }

    // ==== NUEVO: Roles por Id ====
    public Set<Integer> getRolesIds() { return rolesIds; }
    public void setRolesIds(Set<Integer> rolesIds) { this.rolesIds = rolesIds; }

    // ==== NUEVO: Detalle de roles (Id + Nombre) ====
    public List<Map<String, Object>> getRolesDetalle() { return rolesDetalle; }
    public void setRolesDetalle(List<Map<String, Object>> rolesDetalle) { this.rolesDetalle = rolesDetalle; }

    // ==== Helpers opcionales ====
    public void addRolNombre(String nombre) { if (nombre != null) roles.add(nombre); }
    public void addRolId(Integer id) { if (id != null) rolesIds.add(id); }
    public void addRolDetalle(Integer id, String nombre) {
        if (id == null) return;
        Map<String,Object> r = new HashMap<>();
        r.put("Id", id);
        r.put("Nombre", nombre);
        rolesDetalle.add(r);
    }
}

