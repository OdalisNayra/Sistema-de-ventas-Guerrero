package capaDatos;

import capaEntidad.Productos;
import java.sql.*;
import java.util.*;

public class ProductosDAO {

  public static class Pagina {
    public List<Productos> data;
    public int page;
    public int totalPages;
    public int totalRows;
  }

  public Pagina listar(String q, Integer categoriaId, Boolean activo, int page, int size) throws SQLException {
    String where = " WHERE 1=1 ";
    List<Object> params = new ArrayList<>();

    if (q != null && !q.isBlank()) {
      where += " AND (p.Nombre LIKE ? OR p.SKU LIKE ? OR p.Barcode LIKE ?) ";
      String like = "%"+q+"%";
      params.add(like); params.add(like); params.add(like);
    }
    if (categoriaId != null) {
      where += " AND p.IDCategoria = ? ";
      params.add(categoriaId);
    }
    if (activo != null) {
      where += " AND p.Activo = ? ";
      params.add(activo);
    }

    String sqlCount = "SELECT COUNT(*) FROM Productos p " + where;
    String sql = "SELECT p.IDProducto,p.SKU,p.Barcode,p.Nombre,p.Descripcion,p.PrecioUnitario," +
             "p.StockMinimo,p.IDCategoria,p.UnidadBaseId,p.ImpuestoId,p.Activo," +
             "IFNULL(s.Cantidad,0) AS StockActual " +
             "FROM Productos p " +
             "LEFT JOIN Stock s ON s.ProductoId = p.IDProducto AND s.AlmacenId = 1 " +
             where + " ORDER BY p.IDProducto DESC LIMIT ? OFFSET ?";
    
    try (Connection cn = new ConexionBD().Conectar()) {
      int total = 0;
      try (PreparedStatement ps = cn.prepareStatement(sqlCount)) {
        setParams(ps, params);
        try (ResultSet rs = ps.executeQuery()) { if (rs.next()) total = rs.getInt(1); }
      }
      int totalPages = Math.max(1, (int)Math.ceil(total / (double)size));
      int offset = (Math.max(1, page) - 1) * size;

      List<Productos> lista = new ArrayList<>();
      try (PreparedStatement ps = cn.prepareStatement(sql)) {
        List<Object> p2 = new ArrayList<>(params);
        p2.add(size); p2.add(offset);
        setParams(ps, p2);
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) lista.add(map(rs));
        }
      }

      Pagina pg = new Pagina();
      pg.data = lista; pg.page = page; pg.totalPages = totalPages; pg.totalRows = total;
      return pg;
    }
  }

  public Productos obtenerPorId(int id) throws SQLException {
  String sql = "SELECT p.IDProducto,SKU,Barcode,Nombre,Descripcion,PrecioUnitario,StockMinimo," +
               "p.IDCategoria,p.UnidadBaseId,p.ImpuestoId,p.Activo," +
               "IFNULL(s.Cantidad,0) AS StockActual " +
               "FROM Productos p " +
               "LEFT JOIN Stock s ON s.ProductoId = p.IDProducto AND s.AlmacenId = 1 " +
               "WHERE p.IDProducto=?";
  try (Connection cn = new ConexionBD().Conectar();
       PreparedStatement ps = cn.prepareStatement(sql)) {
    ps.setInt(1, id);
    try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
  }
  }

  public int insertar(Productos p) throws SQLException {
    String sql = "INSERT INTO Productos (SKU,Barcode,Nombre,Descripcion,PrecioUnitario,StockMinimo," +
                 "IDCategoria,UnidadBaseId,ImpuestoId,Activo) VALUES (?,?,?,?,?,?,?,?,?,?)";
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      bind(ps, p);
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : 0; }
    }
  }

  /* =========================
   * ACTUALIZAR
   * ========================= */
  public void actualizar(int id, Productos p) throws SQLException {
    String sql = "UPDATE Productos SET SKU=?,Barcode=?,Nombre=?,Descripcion=?,PrecioUnitario=?,StockMinimo=?," +
                 "IDCategoria=?,UnidadBaseId=?,ImpuestoId=?,Activo=? WHERE IDProducto=?";
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement(sql)) {
      bind(ps, p);
      ps.setInt(11, id);
      ps.executeUpdate();
    }
  }

  /* =========================
   * ELIMINAR
   * ========================= */
  public void eliminar(int id) throws SQLException {
    try (Connection cn = new ConexionBD().Conectar();
         PreparedStatement ps = cn.prepareStatement("DELETE FROM Productos WHERE IDProducto=?")) {
      ps.setInt(1, id);
      ps.executeUpdate();
    }
  }

  /* ===== helpers ===== */
  private static void setParams(PreparedStatement ps, List<Object> params) throws SQLException {
    int i=1;
    for(Object o: params){
      if (o == null) ps.setNull(i++, Types.NULL);
      else if (o instanceof Integer) ps.setInt(i++, (Integer)o);
      else if (o instanceof Boolean) ps.setBoolean(i++, (Boolean)o);
      else if (o instanceof String) ps.setString(i++, (String)o);
      else if (o instanceof Double) ps.setDouble(i++, (Double)o);
      else ps.setObject(i++, o);
    }
  }

  private static Productos map(ResultSet rs) throws SQLException {
    Productos p = new Productos();
    p.setIDProducto(rs.getInt("IDProducto"));
    p.setSKU(rs.getString("SKU"));
    p.setBarcode(rs.getString("Barcode"));
    p.setNombre(rs.getString("Nombre"));
    p.setDescripcion(rs.getString("Descripcion"));
    p.setPrecioUnitario(rs.getDouble("PrecioUnitario"));
    p.setStockMinimo(rs.getDouble("StockMinimo"));
    p.setIDCategoria((Integer)rs.getObject("IDCategoria"));
    p.setUnidadBaseId((Integer)rs.getObject("UnidadBaseId"));
    p.setImpuestoId((Integer)rs.getObject("ImpuestoId"));
    p.setActivo(rs.getBoolean("Activo"));
    
      try {
    double sa = rs.getDouble("StockActual");
    if (!rs.wasNull()) p.setStockActual(sa);
  } catch (SQLException ex) {
    // por si viene de un SELECT sin la columna (no debería, pero defensivo)
  }
    return p;
  }

  private static void bind(PreparedStatement ps, Productos p) throws SQLException {
    ps.setString(1, p.getSKU());
    ps.setString(2, p.getBarcode());
    ps.setString(3, p.getNombre());
    ps.setString(4, p.getDescripcion());
    ps.setDouble(5, p.getPrecioUnitario()!=null? p.getPrecioUnitario():0);
    ps.setDouble(6, p.getStockMinimo()!=null? p.getStockMinimo():0);
    if (p.getIDCategoria()!=null) ps.setInt(7, p.getIDCategoria()); else ps.setNull(7, Types.INTEGER);
    if (p.getUnidadBaseId()!=null) ps.setInt(8, p.getUnidadBaseId()); else ps.setNull(8, Types.INTEGER);
    if (p.getImpuestoId()!=null) ps.setInt(9, p.getImpuestoId()); else ps.setNull(9, Types.INTEGER);
    ps.setBoolean(10, p.getActivo()!=null? p.getActivo():true);
  }
  
  public int insertar(Connection cn, capaEntidad.Productos p) throws SQLException {
  String sql = "INSERT INTO Productos (SKU,Barcode,Nombre,Descripcion,PrecioUnitario,StockMinimo," +
               "IDCategoria,UnidadBaseId,ImpuestoId,Activo) VALUES (?,?,?,?,?,?,?,?,?,?)";
  try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
    bind(ps, p);
    ps.executeUpdate();
    try (ResultSet rs = ps.getGeneratedKeys()) { return rs.next() ? rs.getInt(1) : 0; }
  }
  }
  
  public void actualizarCostoPromedio(Connection cn, int idProducto, java.math.BigDecimal costoPromedio) throws SQLException {
  String sql = "UPDATE Productos SET CostoPromedio=? WHERE IDProducto=?";
  try (PreparedStatement ps = cn.prepareStatement(sql)) {
    ps.setBigDecimal(1, costoPromedio);
    ps.setInt(2, idProducto);
    ps.executeUpdate();
  }
  }

}
