package capaNegocio;

import capaDatos.ConexionBD;
import capaDatos.InventarioDAO;
import capaDatos.ProductosDAO;
import capaDatos.StockDAO;
import capaEntidad.Productos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class ProductosNegocio {

  private final ProductosDAO dao = new ProductosDAO();
  private final StockDAO stockDAO = new StockDAO();
  private final InventarioDAO invDAO = new InventarioDAO();

  /** Listado paginado con filtros. */
  public ProductosDAO.Pagina listar(String q, Integer categoriaId, Integer page, Integer size) throws SQLException {
    int p = (page == null || page < 1) ? 1  : page;
    int s = (size == null || size < 1) ? 50 : size;
    // tercer parámetro (activo) lo dejamos null para no filtrar por estado
    return dao.listar(q, categoriaId, null, p, s);
  }

  /** Obtener un producto por ID. */
  public Productos obtenerPorId(int id) throws SQLException {
    return dao.obtenerPorId(id);
  }

  /** Crear producto (sin stock inicial). */
  public int crear(Productos p) throws SQLException {
    validarProducto(p);
    return dao.insertar(p);
  }

  /** Actualizar producto. */
  public void actualizar(int id, Productos p) throws SQLException {
    validarProducto(p);
    dao.actualizar(id, p);
  }

  /** Eliminar (físico). Si prefieres borrado lógico, cambia a UPDATE Productos SET Activo=0. */
  public void eliminar(int id) throws SQLException {
    dao.eliminar(id);
  }

  /* =========================
     Stock inicial + Kardex
     ========================= */

  /** DTO para recibir stock/costo inicial desde el servlet. */
  public static class StockInicial {
    public Integer almacenId;
    public BigDecimal cantidad;
    public BigDecimal costoUnitario;
  }

  /**
   * Crea el producto y, si viene stock inicial, registra:
   *  - CostoPromedio del producto
   *  - Upsert en tabla Stock
   *  - Movimiento INICIAL en Inventario (Kárdex)
   * Todo dentro de UNA SOLA transacción.
   */
  public int crearConStockInicial(Productos p, StockInicial si) throws Exception {
    validarProducto(p);

    try (Connection cn = new ConexionBD().Conectar()) {
      cn.setAutoCommit(false);
      try {
        // 1) Insertar producto
        int idProd = dao.insertar(cn, p);

        // 2) Si viene stock inicial, registrar stock + kardex
        if (si != null
            && si.almacenId != null
            && si.cantidad != null && si.cantidad.compareTo(BigDecimal.ZERO) > 0
            && si.costoUnitario != null) {

          // 2.1) Actualizar costo promedio del producto
          dao.actualizarCostoPromedio(cn, idProd, si.costoUnitario);

          // 2.2) Upsert en Stock
          stockDAO.upsertInicial(cn, idProd, si.almacenId, si.cantidad, si.costoUnitario);

          // 2.3) Movimiento INICIAL en Kárdex
          invDAO.insertarMovimiento(
              cn, idProd, si.almacenId,
              "INICIAL", "INICIAL", null,
              si.cantidad, null, si.costoUnitario, null
          );
        }

        cn.commit();
        return idProd;

      } catch (Exception ex) {
        cn.rollback();
        throw ex;
      } finally {
        cn.setAutoCommit(true);
      }
    }
  }

  /* ===== Validaciones básicas ===== */
  private void validarProducto(Productos p) {
    if (p == null) throw new IllegalArgumentException("Producto requerido");
    if (p.getNombre() == null || p.getNombre().isBlank())
      throw new IllegalArgumentException("El nombre es obligatorio");
    if (p.getImpuestoId() == null)
      throw new IllegalArgumentException("ImpuestoId es obligatorio");
    // Precio/Stock pueden ser 0; si quieres, agrega más reglas aquí.
  }
}
