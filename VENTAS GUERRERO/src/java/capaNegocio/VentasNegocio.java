package capaNegocio;

import capaDatos.VentasDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class VentasNegocio {

    private final VentasDAO ventasDAO = new VentasDAO();

    /**
     * Registra una venta a partir del carrito.
     *
     * @param idUsuario    puede ser null si no hay usuario en sesión
     * @param totalCarrito total del carrito (con IGV)
     * @param items        lista de ítems: cada Map debe tener "sku", "price", "qty"
     * @param metodoPago   EFECTIVO / TARJETA / etc. (solo se usa a nivel de frontend/boleta)
     * @return IDVenta generado
     */
    public long registrarVentaDesdeCarrito(Integer idUsuario,
                                           double totalCarrito,
                                           List<Map<String, Object>> items,
                                           String metodoPago) throws SQLException {

        // Por ahora solamente lo validamos; no se guarda en BD.
        if (metodoPago == null || metodoPago.isBlank()) {
            metodoPago = "EFECTIVO";
        }

        // La BD sigue recibiendo siempre CondicionPago = 'CONTADO'
        return ventasDAO.registrarVentaDesdeCarrito(idUsuario, totalCarrito, items);
    }
    
    public List<Map<String, Object>> listarVentas() throws SQLException {
    return ventasDAO.listarVentas();
    }
}



