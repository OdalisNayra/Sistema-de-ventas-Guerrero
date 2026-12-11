package capaDatos;

import capaEntidad.Usuario;

import java.sql.*;
import java.util.*;

/**
 * DAO de Usuarios con compatibilidad hacia atrás y extensiones
 * para trabajar roles por Id (usable desde el front usuarios.js).
 */
public class UsuariosDAO {

    // ======== YA EXISTENTES (se dejan igual) ========

    public Optional<Usuario> findByNombreUsuario(String user) throws SQLException {
        String sql = """
            SELECT IDUsuario, NombreUsuario, HashPassword, Email, Estado
            FROM Usuarios
            WHERE NombreUsuario = ?
            LIMIT 1
        """;

        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("IDUsuario"));
                u.setNombreUsuario(rs.getString("NombreUsuario"));
                u.setHashPassword(rs.getString("HashPassword"));
                u.setEmail(rs.getString("Email"));
                u.setEstado(rs.getBoolean("Estado"));
                u.setRoles(cargarRolesNombres(cn, u.getIdUsuario()));
                return Optional.of(u);
            }
        }
    }

    public Optional<Usuario> findByLogin(String login) throws SQLException {
        String sql = """
          SELECT u.IDUsuario, u.NombreUsuario, u.HashPassword, u.Email, u.Estado
          FROM Usuarios u
          WHERE u.NombreUsuario = ? OR u.Email = ?
          LIMIT 1
        """;

        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            System.out.println("[UsuariosDAO] Catalog: " + cn.getCatalog() + " login=" + login);

            ps.setString(1, login);
            ps.setString(2, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("[UsuariosDAO] No se encontró el usuario");
                    return Optional.empty();
                }

                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("IDUsuario"));
                u.setNombreUsuario(rs.getString("NombreUsuario"));
                u.setHashPassword(rs.getString("HashPassword"));
                u.setEmail(rs.getString("Email"));
                u.setEstado(rs.getBoolean("Estado"));

                // Cargar roles (por nombre)
                u.setRoles(getRolesByUsuarioIdNombres(u.getIdUsuario(), cn));
                return Optional.of(u);
            }
        }
    }

    // helper (existente) - roles por nombre usando la conexión dada
    private Set<String> getRolesByUsuarioIdNombres(int idUsuario, Connection cn) throws SQLException {
        String sql = """
          SELECT r.Nombre
          FROM UsuarioRol ur
          JOIN Rol r ON r.Id = ur.RolId
          WHERE ur.UsuarioId = ?
        """;
        Set<String> roles = new HashSet<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) roles.add(rs.getString(1));
            }
        }
        return roles;
    }

    // helper (existente) - roles por nombre abriendo su propia conexión
    private Set<String> cargarRolesNombres(Connection cn, int usuarioId) throws SQLException {
        String sql = """
            SELECT r.Nombre
            FROM UsuarioRol ur
            JOIN Rol r ON r.Id = ur.RolId
            WHERE ur.UsuarioId = ?
        """;
        Set<String> roles = new HashSet<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) roles.add(rs.getString(1));
            }
        }
        return roles;
    }

    public Map<String,Object> listarPaginado(String q, int page, int size) {
        String where = (q==null || q.isBlank()) ? "" : " WHERE (u.NombreUsuario LIKE ? OR u.Email LIKE ?) ";
        String sqlData = """
          SELECT u.IDUsuario, u.NombreUsuario, u.Email, u.Estado
          FROM Usuarios u
        """ + where + " ORDER BY u.IDUsuario DESC LIMIT ? OFFSET ?";
        String sqlCount = "SELECT COUNT(*) FROM Usuarios u " + where;

        try (Connection cn = new ConexionBD().Conectar()) {
            int offset = (page-1)*size;

            long total;
            try (PreparedStatement ps = cn.prepareStatement(sqlCount)) {
                int i=1;
                if (!where.isBlank()) { ps.setString(i++,"%"+q+"%"); ps.setString(i++,"%"+q+"%"); }
                try (ResultSet rs = ps.executeQuery()) { rs.next(); total = rs.getLong(1); }
            }

            List<Map<String,Object>> rows = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(sqlData)) {
                int i=1;
                if (!where.isBlank()) { ps.setString(i++,"%"+q+"%"); ps.setString(i++,"%"+q+"%"); }
                ps.setInt(i++, size);
                ps.setInt(i, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String,Object> row = new HashMap<>();
                        row.put("IDUsuario", rs.getInt("IDUsuario"));
                        row.put("NombreUsuario", rs.getString("NombreUsuario"));
                        row.put("Email", rs.getString("Email"));
                        row.put("Estado", rs.getBoolean("Estado"));
                        rows.add(row);
                    }
                }
            }
            long totalPages = (total + size - 1) / size;
            Map<String,Object> pagina = new HashMap<>();
            pagina.put("data", rows);
            pagina.put("totalRows", total);
            pagina.put("totalPages", totalPages);
            pagina.put("page", page);
            return pagina;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int insertar(String nombreUsuario, String hash, String email, boolean estado) throws SQLException {
        String sql = "INSERT INTO Usuarios (NombreUsuario, HashPassword, Email, Estado) VALUES (?,?,?,?)";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, hash);
            if (email == null || email.isBlank()) ps.setNull(3, Types.VARCHAR); else ps.setString(3, email);
            ps.setBoolean(4, estado);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); return rs.getInt(1); }
        }
    }

    public void actualizar(int id, String email, boolean estado) throws SQLException {
        String sql = "UPDATE Usuarios SET Email=?, Estado=? WHERE IDUsuario=?";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (email == null || email.isBlank()) ps.setNull(1, Types.VARCHAR); else ps.setString(1, email);
            ps.setBoolean(2, estado);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void actualizarPassword(int id, String hash) throws SQLException {
        String sql = "UPDATE Usuarios SET HashPassword=? WHERE IDUsuario=?";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection cn = new ConexionBD().Conectar()) {
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM UsuarioRol WHERE UsuarioId=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM Usuarios WHERE IDUsuario=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    public void reemplazarRoles(int idUsuario, String[] roles) throws SQLException {
        if (roles == null) roles = new String[0];
        try (Connection cn = new ConexionBD().Conectar()) {
            cn.setAutoCommit(false);
            try (PreparedStatement del = cn.prepareStatement("DELETE FROM UsuarioRol WHERE UsuarioId=?")) {
                del.setInt(1, idUsuario);
                del.executeUpdate();
            }
            String sqlIns = """
              INSERT INTO UsuarioRol (UsuarioId, RolId)
              SELECT ?, r.Id FROM Rol r WHERE r.Nombre = ?
            """;
            try (PreparedStatement ins = cn.prepareStatement(sqlIns)) {
                for (String rol : roles) {
                    ins.setInt(1, idUsuario);
                    ins.setString(2, rol);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            cn.commit();
        }
    }

    // ======== NUEVOS MÉTODOS (para front usuarios.js) ========

    /** Catálogo de roles Id/Nombre */
    public Map<String,Object> listarRoles() {
        String sql = "SELECT Id, Nombre FROM Rol ORDER BY Nombre";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Map<String,Object>> rows = new ArrayList<>();
            while (rs.next()) {
                Map<String,Object> r = new HashMap<>();
                r.put("Id", rs.getInt("Id"));
                r.put("Nombre", rs.getString("Nombre"));
                rows.add(r);
            }
            Map<String,Object> out = new HashMap<>();
            out.put("data", rows);
            return out;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Listado con Roles:[{Id,Nombre}] + filtros por q, rolId, estado */
    public Map<String,Object> listarConRoles(String q, Integer rolId, String estado, int page, int size) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
          SELECT u.IDUsuario, u.NombreUsuario, u.Email, u.Estado,
                 r.Id AS RId, r.Nombre AS RNombre
          FROM Usuarios u
          LEFT JOIN UsuarioRol ur ON ur.UsuarioId = u.IDUsuario
          LEFT JOIN Rol r ON r.Id = ur.RolId
          WHERE 1=1
        """);

        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sb.append(" AND (u.NombreUsuario LIKE ? OR u.Email LIKE ? OR r.Nombre LIKE ?) ");
            String like = "%"+q+"%"; args.add(like); args.add(like); args.add(like);
        }
        if (rolId != null) { sb.append(" AND ur.RolId = ? "); args.add(rolId); }
        if (estado != null && !estado.isBlank()) {
            sb.append(" AND u.Estado = ? "); args.add("1".equals(estado));
        }
        sb.append(" ORDER BY u.IDUsuario DESC LIMIT ? OFFSET ? ");
        int offset = Math.max(0, (page-1)) * size;
        args.add(size); args.add(offset);

        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sb.toString())) {

            for (int i=0; i<args.size(); i++) ps.setObject(i+1, args.get(i));

            Map<Integer, Map<String,Object>> byId = new LinkedHashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("IDUsuario");
                    Map<String,Object> u = byId.get(id);
                    if (u == null) {
                        u = new LinkedHashMap<>();
                        u.put("IDUsuario", id);
                        u.put("NombreUsuario", rs.getString("NombreUsuario"));
                        u.put("Email", rs.getString("Email"));
                        u.put("Estado", rs.getBoolean("Estado"));
                        u.put("Roles", new ArrayList<Map<String,Object>>());
                        byId.put(id, u);
                    }
                    int rid = rs.getInt("RId");
                    if (!rs.wasNull()) {
                        @SuppressWarnings("unchecked")
                        List<Map<String,Object>> roles = (List<Map<String,Object>>) u.get("Roles");
                        Map<String,Object> r = new HashMap<>();
                        r.put("Id", rid);
                        r.put("Nombre", rs.getString("RNombre"));
                        if (roles.stream().noneMatch(x -> String.valueOf(x.get("Id")).equals(String.valueOf(rid))))
                            roles.add(r);
                    }
                }
            }

            Map<String,Object> out = new HashMap<>();
            out.put("data", new ArrayList<>(byId.values()));
            return out;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Detalle con Roles:[{Id,Nombre}] */
    public Map<String,Object> detalleConRoles(int idUsuario) {
        String sql = "SELECT IDUsuario, NombreUsuario, Email, Estado FROM Usuarios WHERE IDUsuario=?";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Map<String,Object> u = new LinkedHashMap<>();
                u.put("IDUsuario", rs.getInt("IDUsuario"));
                u.put("NombreUsuario", rs.getString("NombreUsuario"));
                u.put("Email", rs.getString("Email"));
                u.put("Estado", rs.getBoolean("Estado"));
                u.put("Roles", getRolesDetalleByUsuarioId(idUsuario, cn)); // [{Id,Nombre}]
                return u;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // helper NUEVO: listado de roles detalle para un usuario usando conexión abierta
    private List<Map<String,Object>> getRolesDetalleByUsuarioId(int idUsuario, Connection cn) throws SQLException {
        String sql = """
          SELECT r.Id, r.Nombre
          FROM UsuarioRol ur
          JOIN Rol r ON r.Id = ur.RolId
          WHERE ur.UsuarioId = ?
          ORDER BY r.Nombre
        """;
        List<Map<String,Object>> out = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> r = new HashMap<>();
                    r.put("Id", rs.getInt("Id"));
                    r.put("Nombre", rs.getString("Nombre"));
                    out.add(r);
                }
            }
        }
        return out;
    }

    /** Asigna roles por Id (reemplazo completo) */
    public void reemplazarRolesIds(int idUsuario, List<Integer> rolesIds) throws SQLException {
        if (rolesIds == null) rolesIds = List.of();
        try (Connection cn = new ConexionBD().Conectar()) {
            cn.setAutoCommit(false);
            try (PreparedStatement del = cn.prepareStatement("DELETE FROM UsuarioRol WHERE UsuarioId=?")) {
                del.setInt(1, idUsuario); del.executeUpdate();
            }
            if (!rolesIds.isEmpty()) {
                try (PreparedStatement ins = cn.prepareStatement("INSERT INTO UsuarioRol (UsuarioId, RolId) VALUES (?,?)")) {
                    for (Integer rid : rolesIds) {
                        ins.setInt(1, idUsuario);
                        ins.setInt(2, rid);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
            cn.commit();
        }
    }

    /** Actualiza también el NombreUsuario (opcional) */
    public void actualizarDatos(int id, String nombreUsuario, String email, Boolean estado) throws SQLException {
        String sql = "UPDATE Usuarios SET "
                   + "NombreUsuario = COALESCE(?, NombreUsuario), "
                   + "Email = ?, "
                   + "Estado = COALESCE(?, Estado) "
                   + "WHERE IDUsuario = ?";
        try (Connection cn = new ConexionBD().Conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, nombreUsuario);
            if (email == null || email.isBlank()) ps.setNull(i++, Types.VARCHAR); else ps.setString(i++, email);
            if (estado == null) ps.setNull(i++, Types.BOOLEAN); else ps.setBoolean(i++, estado);
            ps.setInt(i, id);
            ps.executeUpdate();
        }
    }
}

