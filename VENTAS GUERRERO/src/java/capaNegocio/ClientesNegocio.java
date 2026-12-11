package capaNegocio;

import capaDatos.ClientesDAO;
import capaEntidad.Clientes;

import java.sql.SQLException;
import java.util.regex.Pattern;


public class ClientesNegocio {
  private final ClientesDAO dao = new ClientesDAO();

  public ClientesDAO.Pagina listar(String q, Integer tipoDocId, int page, int size) throws SQLException {
    int p = page <= 0 ? 1 : page;
    int s = size <= 0 ? 50 : size;
    return dao.listar(q, tipoDocId, p, s);
  }

  public ClientesDAO.Pagina listar(String q, Integer tipoDocId, Boolean activo, int page, int size) throws SQLException {
    int p = page <= 0 ? 1 : page;
    int s = size <= 0 ? 50 : size;

    try {
      // Intentar llamar al método nuevo del DAO
      var m = dao.getClass().getMethod(
          "listar", String.class, Integer.class, Boolean.class, int.class, int.class
      );
      Object res = m.invoke(dao, q, tipoDocId, activo, p, s);
      return (ClientesDAO.Pagina) res;
    } catch (NoSuchMethodException nsme) {
      // Aún no implementado en DAO: usar versión previa
      return dao.listar(q, tipoDocId, p, s);
    } catch (Exception e) {
      // Convertir cualquier error de reflexión en SQLException consistente con la capa
      throw new SQLException("Error invocando listar con estado en DAO", e);
    }
  }

  public Clientes obtenerPorId(int id) throws SQLException {
    return dao.obtenerPorId(id);
  }

  public int crear(Clientes c) throws SQLException {
    validar(c);
    return dao.insertar(c);
  }

  public void actualizar(int id, Clientes c) throws SQLException {
    validar(c);
    dao.actualizar(id, c);
  }

  private static final Pattern EMAIL_RX = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

  private void validar(Clientes c) {
    if (c == null) throw new IllegalArgumentException("Cliente requerido");

    if (c.getNombre() == null || c.getNombre().isBlank()) {
      throw new IllegalArgumentException("El nombre es obligatorio");
    }

    // Email opcional (valida si viene)
    if (c.getEmail() != null && !c.getEmail().isBlank()) {
      if (!EMAIL_RX.matcher(c.getEmail()).matches()) {
        throw new IllegalArgumentException("Email no válido");
      }
    }

    // Documento: reglas mínimas. El largo específico (DNI=8 / RUC=11) lo validamos en el front.
    // Si quieres forzarlo también aquí, descomenta y ajusta según tus IDs/códigos:
    //
    // if (c.getTipoDocId() != null && c.getNroDoc() != null) {
    //   String doc = c.getNroDoc().trim();
    //   // Ejemplo: si manejas por IDs (DNI=1, RUC=2)
    //   if (c.getTipoDocId() == 1 && doc.length() != 8)
    //     throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
    //   if (c.getTipoDocId() == 2 && doc.length() != 11)
    //     throw new IllegalArgumentException("El RUC debe tener 11 dígitos");
    // }
  }
}

