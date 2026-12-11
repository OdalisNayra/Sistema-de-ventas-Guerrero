package capaDatos;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VentasDAO {

    private final ConexionBD conexion = new ConexionBD();

    // Configuración por defecto (ajusta si usas otros IDs)
    private static final int ID_CLIENTE_GENERICO   = 1;   // Clientes.IDCliente
    private static final int ID_MONEDA_PEN         = 1;   // Moneda.Id
    private static final int ID_TIPO_COMP_BOLETA   = 2;   // TipoComprobante.Id
    private static final String SERIE_BOLETA       = "B001";
    private static final int ID_ALMACEN_PRINCIPAL  = 1;   // Almacen.Id
    private static final int ID_IMP_IGV_18         = 1;   // Impuesto.Id IGV 18%
    private static final double TASA_IGV           = 0.18;

    /**
     * Registra una venta completa (Ventas + DetalleVentas + Stock).
     * items: lista de mapas con claves "sku", "price", "qty".
     * Devuelve el IDVenta generado.
     *
     * @param idUsuario    puede ser null si no hay usuario en sesión
     * @param metodoPago   EFECTIVO / TARJETA / etc.
     */
    public long registrarVentaDesdeCarrito(Integer idUsuario,
                                       double totalCarrito,
                                       List<Map<String, Object>> items) throws SQLException {

    Connection cn = null;
    try {
        cn = conexion.Conectar();
        cn.setAutoCommit(false);

        // 1) Calcular subtotal e IGV
        double total      = totalCarrito;
        double subtotal   = total / (1.0 + TASA_IGV);
        double impuestos  = total - subtotal;

        // 2) Obtener correlativo
        long correlativo;
        String numeroStr;

        String sqlCorr =
            "SELECT IFNULL(MAX(CAST(Numero AS UNSIGNED)), 0) AS Ultimo " +
            "FROM Ventas " +
            "WHERE TipoCompId = ? AND Serie = ? FOR UPDATE";

        try (PreparedStatement ps = cn.prepareStatement(sqlCorr)) {
            ps.setInt(1, ID_TIPO_COMP_BOLETA);
            ps.setString(2, SERIE_BOLETA);

            try (ResultSet rs = ps.executeQuery()) {
                long ultimo = 0;
                if (rs.next()) {
                    ultimo = rs.getLong("Ultimo");
                }
                correlativo = ultimo + 1;
            }
        }

        numeroStr = String.format("%08d", correlativo);

        // 3) Insertar en Ventas
        String sqlVenta = "INSERT INTO Ventas (" +
                "FechaVenta, IDCliente, IDUsuario, TipoCompId, Serie, Numero, " +
                "MonedaId, CondicionPago, DiasCredito, Subtotal, Impuestos, TotalVenta, EstadoVenta" +
                ") VALUES (NOW(), ?, ?, ?, ?, ?, ?, 'CONTADO', NULL, ?, ?, ?, 'EMITIDO')";

        long idVenta;

        try (PreparedStatement psVenta =
                     cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {

            psVenta.setInt(1, ID_CLIENTE_GENERICO);

            // IDUsuario puede ser null
            if (idUsuario != null) {
                psVenta.setInt(2, idUsuario);
            } else {
                psVenta.setNull(2, Types.INTEGER);
            }

            psVenta.setInt(3, ID_TIPO_COMP_BOLETA);
            psVenta.setString(4, SERIE_BOLETA);
            psVenta.setString(5, numeroStr);
            psVenta.setInt(6, ID_MONEDA_PEN);
            psVenta.setDouble(7, subtotal);
            psVenta.setDouble(8, impuestos);
            psVenta.setDouble(9, total);

            psVenta.executeUpdate();

            try (ResultSet rs = psVenta.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("No se obtuvo IDVenta generado.");
                }
                idVenta = rs.getLong(1);
            }
        }

        // 4) Insertar detalle + actualizar stock
        String sqlFindProd = "SELECT IDProducto FROM Productos WHERE SKU = ?";
        String sqlDet = "INSERT INTO DetalleVentas (" +
                "IDVenta, IDProducto, CantidadVendida, PrecioUnitario, Descuento, " +
                "ImpuestoId, IgvMonto, TotalLinea" +
                ") VALUES (?, ?, ?, ?, 0, ?, ?, ?)";

        String sqlStock = "UPDATE Stock SET Cantidad = Cantidad - ? " +
                          "WHERE ProductoId = ? AND AlmacenId = ?";

        try (PreparedStatement psFind  = cn.prepareStatement(sqlFindProd);
             PreparedStatement psDet   = cn.prepareStatement(sqlDet);
             PreparedStatement psStock = cn.prepareStatement(sqlStock)) {

            for (Map<String, Object> item : items) {
                String sku    = (String) item.get("sku");
                Number priceN = (Number) item.get("price");
                Number qtyN   = (Number) item.get("qty");

                double price      = priceN.doubleValue();
                double qty        = qtyN.doubleValue();
                double totalLinea = price * qty;
                double subLinea   = totalLinea / (1.0 + TASA_IGV);
                double igvLinea   = totalLinea - subLinea;

                // Buscar producto por SKU
                psFind.setString(1, sku);
                int idProducto;
                try (ResultSet rs = psFind.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("No se encontró producto con SKU " + sku);
                    }
                    idProducto = rs.getInt("IDProducto");
                }

                // Insertar detalle
                psDet.setLong(1, idVenta);
                psDet.setInt(2, idProducto);
                psDet.setDouble(3, qty);
                psDet.setDouble(4, price);
                psDet.setInt(5, ID_IMP_IGV_18);
                psDet.setDouble(6, igvLinea);
                psDet.setDouble(7, totalLinea);
                psDet.addBatch();

                // Actualizar stock
                psStock.setDouble(1, qty);
                psStock.setInt(2, idProducto);
                psStock.setInt(3, ID_ALMACEN_PRINCIPAL);
                psStock.addBatch();
            }

            psDet.executeBatch();
            psStock.executeBatch();
        }

        cn.commit();
        return idVenta;

    } catch (SQLException ex) {
        if (cn != null) {
            try { cn.rollback(); } catch (SQLException ignore) {}
        }
        throw ex;
    } finally {
        if (cn != null) {
            try { cn.setAutoCommit(true); } catch (SQLException ignore) {}
            conexion.Desconectar();
        }
    }
    }

 public List<Map<String, Object>> listarVentas() throws SQLException {
    String sql = "SELECT IDVenta, FechaVenta, CondicionPago, TotalVenta " +
                 "FROM Ventas " +
                 "ORDER BY IDVenta DESC";

    List<Map<String, Object>> lista = new ArrayList<>();

    try (Connection cn = conexion.Conectar();
         PreparedStatement ps = cn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            Map<String, Object> v = new HashMap<>();
            v.put("id", rs.getLong("IDVenta"));
            v.put("fecha", rs.getTimestamp("FechaVenta")); // lo formateamos en JS
            v.put("metodo", rs.getString("CondicionPago"));
            v.put("total", rs.getDouble("TotalVenta"));
            // Por ahora cliente fijo, porque usas cliente genérico
            v.put("cliente", "Cliente genérico");
            lista.add(v);
        }
    }
    return lista;
 }
}



