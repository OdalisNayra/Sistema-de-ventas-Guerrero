package capaDatos;

import capaEntidad.Clientes;
import java.sql.*;
import java.util.*;

public class ClientesDAO {

  public static class Pagina {
    public List<Clientes> data;
    public int page;
    public int totalPages;
    public long totalRows;
  }

  private Clientes map(ResultSet rs) throws SQLException {
    Clientes c = new Clientes();
    c.setIDCliente(rs.getInt("IDCliente"));
    c.setTipoDocId((Integer)rs.getObject("TipoDocId"));
    c.setNroDoc(rs.getString("NroDoc"));
    c.setNombre(rs.getString("Nombre"));
    c.setApellido(rs.getString("Apellido"));
    c.setDireccion(rs.getString("Direccion"));
    c.setTelefono(rs.getString("Telefono"));
    c.setEmail(rs.getString("Email"));
    c.setEstado(rs.getBoolean("Estado"));
    return c;
  }

  /* ==========================================================
   * Listar (versión original) - sin filtro de estado
   * ========================================================== */
  public Pagina listar(String q, Integer tipoDocId, int page, int size) throws SQLException {
    String where = " WHERE 1=1 ";
    List<Object> params = new ArrayList<>();

    if (q != null && !q.isBlank()) {
      where += " AND (Nombre LIKE ? OR Apellido LIKE ? OR NroDoc LIKE ?) ";
      String like = "%" + q.trim() + "%";
      params.add(like); params.add(like); params.add(like);
    }
    if (tipoDocId != null) { where += " AND TipoDocId = ? "; params.add(tipoDocId); }

    String sqlCount = "SELECT COUNT(*) FROM Clientes" + where;
    String sqlData  = "SELECT IDCliente,TipoDocId,NroDoc,Nombre,Apellido,Direccion,Telefono,Email,Estado " +
                      "FROM Clientes " + where + " ORDER BY IDCliente DESC LIMIT ? OFFSET ?";

    try (Connection cn = new ConexionBD().Conectar()) {
      long total = execCount(cn, sqlCount, params);

      List<Clientes> lista = new ArrayList<>();
      try (PreparedStatement ps = cn.prepareStatement(sqlData)) {
        int idx = bindParams(ps, params, 1);
        ps.setInt(idx++, size);
        ps.setInt(idx, (page-1)*size);
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) lista.add(map(rs));
        }
      }

      Pagina p = new Pagina();
      p.data = lista;
      p.page = page;
      p.totalRows = total;
      p.totalPages = (int)Math.max(1, Math.ceil(total/(double)size));
      return p;
    }
  }

  /* ==========================================================
   * Listar (NUEVO) - con filtro opcional de estado (activo)
   * ========================================================== */
  public Pagina listar(String q, Integer tipoDocId, Boolean activo, int page, int size) throws SQLException {
    String where = " WHERE 1=1 ";
    List<Object> params = new ArrayList<>();

    if (q != null && !q.isBlank()) {
      where += " AND (Nombre LIKE ? OR Apellido LIKE ? OR NroDoc LIKE ?) ";
      String like = "%" + q.trim() + "%";
      params.add(like); params.add(like); params.add(like);
    }
    if (tipoDocId != null) { where += " AND TipoDocId = ? "; params.add(tipoDocId); }
    if (activo != null)    { where += " AND Estado = ? ";    params.add(activo); }

    String sqlCount = "SELECT COUNT(*) FROM Clientes" + where;
    String sqlData  = "SELECT IDCliente,TipoDocId,NroDoc,Nombre,Apellido,Direccion,Telefono,Email,Estado " +
                      "FROM Clientes " + where + " ORDER BY IDCliente DESC LIMIT ? OFFSET ?";

    try (Connection cn = new ConexionBD().Conectar()) {
      long total = execCount(cn, sqlCount, params);

      List<Clientes> lista = new ArrayList<>();
      try (PreparedStatement ps = cn.prepareStatement(sqlData)) {
        int idx = bindParams(ps, params, 1);
        ps.setInt(idx++, size);
        ps.setInt(idx, (page-1)*size);
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) lista.add(map(rs));
        }
      }

      Pagina p = new Pagina();
      p.data = lista;
      p.page = page;
      p.totalRows = total;
      p.totalPages = (int)Math.max(1, Math.ceil(total/(double)size));
      return p;
    }
  }

  /* ==================== utilitarios comunes ==================== */
  private long execCount(Connection cn, String sqlCount, List<Object> params) throws SQLException {
    try (PreparedStatement ps = cn.prepareStatement(sqlCount)) {
      bindParams(ps, params, 1);
      try (ResultSet rs = ps.executeQuery()) {
        rs.next();
        return rs.getLong(1);
      }
    }
  }

  /** Bindea params con inferencia simple de tipo (null -> VARCHAR por defecto) */
  private int bindParams(PreparedStatement ps, List<Object> params, int startIndex) throws SQLException {
    int idx = startIndex;
    for (Object p : params) {
      if (p == null) {
        // tipo genérico seguro; para Estado usamos setBoolean cuando no es null
        ps.setNull(idx++, Types.VARCHAR);
      } else if (p instanceof Boolean) {
        ps.setBoolean(idx++, (Boolean) p);
      } else if (p instanceof Integer) {
        ps.setInt(idx++, (Integer) p);
      } else if (p instanceof Long) {
        ps.setLong(idx++, (Long) p);
      } else {
        ps.setString(idx++, p.toString());
      }
    }
    return idx;
  }

  /* ==================== CRUD ==================== */

  public Clientes obtenerPorId(int id) throws SQLException {
    String sql = "SELECT IDCliente,TipoDocId,NroDoc,Nombre,Apellido,Direccion,Telefono,Email,Estado " +
                 "FROM Clientes WHERE IDCliente=?";
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) { return rs.next()? map(rs): null; }
    }
  }

  public int insertar(Clientes c) throws SQLException {
    String sql = "INSERT INTO Clientes (TipoDocId,NroDoc,Nombre,Apellido,Direccion,Telefono,Email,Estado) " +
                 "VALUES (?,?,?,?,?,?,?,?)";
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setObject(1, c.getTipoDocId(), Types.TINYINT);
      ps.setString(2, c.getNroDoc());
      ps.setString(3, c.getNombre());
      ps.setString(4, c.getApellido());
      ps.setString(5, c.getDireccion());
      ps.setString(6, c.getTelefono());
      ps.setString(7, c.getEmail());
      ps.setBoolean(8, c.getEstado()!=null? c.getEstado(): true);
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next()? rs.getInt(1): 0; }
    } catch (SQLException ex) {
      // índice único: uq_cli_doc (TipoDocId, NroDoc)
      if (ex.getSQLState()!=null && "23000".equals(ex.getSQLState())) {
        throw new SQLException("El documento ya está registrado.", ex);
      }
      if (ex.getMessage()!=null && ex.getMessage().toLowerCase().contains("uq_cli_doc")) {
        throw new SQLException("El documento ya está registrado.", ex);
      }
      throw ex;
    }
  }

  public void actualizar(int id, Clientes c) throws SQLException {
    String sql = "UPDATE Clientes SET TipoDocId=?,NroDoc=?,Nombre=?,Apellido=?,Direccion=?,Telefono=?,Email=?,Estado=? " +
                 "WHERE IDCliente=?";
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement(sql)) {
      ps.setObject(1, c.getTipoDocId(), Types.TINYINT);
      ps.setString(2, c.getNroDoc());
      ps.setString(3, c.getNombre());
      ps.setString(4, c.getApellido());
      ps.setString(5, c.getDireccion());
      ps.setString(6, c.getTelefono());
      ps.setString(7, c.getEmail());
      ps.setBoolean(8, c.getEstado()!=null? c.getEstado(): true);
      ps.setInt(9, id);
      ps.executeUpdate();
    } catch (SQLException ex) {
      if (ex.getSQLState()!=null && "23000".equals(ex.getSQLState())) {
        throw new SQLException("El documento ya está registrado.", ex);
      }
      if (ex.getMessage()!=null && ex.getMessage().toLowerCase().contains("uq_cli_doc")) {
        throw new SQLException("El documento ya está registrado.", ex);
      }
      throw ex;
    }
  }
}

