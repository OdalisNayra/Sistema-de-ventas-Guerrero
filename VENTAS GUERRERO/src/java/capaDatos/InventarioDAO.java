package capaDatos;

import java.math.BigDecimal;
import java.sql.*;
import java.time.Instant;

public class InventarioDAO {

  /** Inserta un movimiento en el Kárdex (Inventario). */
  public void insertarMovimiento(Connection cn,
                                 int productoId, int almacenId,
                                 String tipoMovimiento,   // 'IN','OUT','AJUSTE','INICIAL'
                                 String origenTipo,       // 'COMPRA','VENTA','INICIAL',...
                                 Long   origenId,         // null si no aplica
                                 BigDecimal cantidad,
                                 Timestamp fechaMovimiento,   // null -> now
                                 BigDecimal costoUnitario,
                                 Integer usuarioResponsable   // null si no aplica
  ) throws SQLException {

    if (fechaMovimiento == null) fechaMovimiento = Timestamp.from(Instant.now());

    String sql = "INSERT INTO Inventario " +
      "(IDProducto, AlmacenId, TipoMovimiento, OrigenTipo, OrigenId, Cantidad, FechaMovimiento, CostoUnitario, UsuarioResponsable) " +
      "VALUES (?,?,?,?,?,?,?,?,?)";

    try (PreparedStatement ps = cn.prepareStatement(sql)) {
      ps.setInt(1, productoId);
      ps.setInt(2, almacenId);
      ps.setString(3, tipoMovimiento);
      ps.setString(4, origenTipo);
      if (origenId == null) ps.setNull(5, Types.BIGINT); else ps.setLong(5, origenId);
      ps.setBigDecimal(6, cantidad);
      ps.setTimestamp(7, fechaMovimiento);
      ps.setBigDecimal(8, costoUnitario);
      if (usuarioResponsable == null) ps.setNull(9, Types.INTEGER); else ps.setInt(9, usuarioResponsable);
      ps.executeUpdate();
    }
  }
}
