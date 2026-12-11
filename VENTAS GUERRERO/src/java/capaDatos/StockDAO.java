package capaDatos;

import java.math.BigDecimal;
import java.sql.*;

public class StockDAO {

  /** Inserta o actualiza Stock para un producto/almacén en modo INICIAL. */
  public void upsertInicial(Connection cn, int productoId, int almacenId,
                            BigDecimal cantidad, BigDecimal costoUnitario) throws SQLException {

    // ¿Ya existe?
    String sel = "SELECT Cantidad, CostoPromedio FROM Stock WHERE ProductoId=? AND AlmacenId=? FOR UPDATE";
    try (PreparedStatement ps = cn.prepareStatement(sel)) {
      ps.setInt(1, productoId);
      ps.setInt(2, almacenId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          // Suma cantidad y fija costo promedio al costo inicial
          String upd = "UPDATE Stock SET Cantidad = Cantidad + ?, CostoPromedio = ? WHERE ProductoId=? AND AlmacenId=?";
          try (PreparedStatement up = cn.prepareStatement(upd)) {
            up.setBigDecimal(1, cantidad);
            up.setBigDecimal(2, costoUnitario);
            up.setInt(3, productoId);
            up.setInt(4, almacenId);
            up.executeUpdate();
          }
        } else {
          String ins = "INSERT INTO Stock (ProductoId, AlmacenId, Cantidad, CostoPromedio) VALUES (?,?,?,?)";
          try (PreparedStatement in = cn.prepareStatement(ins)) {
            in.setInt(1, productoId);
            in.setInt(2, almacenId);
            in.setBigDecimal(3, cantidad);
            in.setBigDecimal(4, costoUnitario);
            in.executeUpdate();
          }
        }
      }
    }
  }
}
