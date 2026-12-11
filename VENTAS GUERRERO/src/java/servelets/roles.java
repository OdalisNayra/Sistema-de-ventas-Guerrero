package servelets;

import capaNegocio.UsuariosNegocio;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * GET /api/roles  ->  { "data": [ { "Id":1, "Nombre":"ADMIN" }, ... ] }
 */
@WebServlet(name="RolesServlet", urlPatterns={"/api/roles"})
public class roles extends HttpServlet {
  private final UsuariosNegocio negocio = new UsuariosNegocio();
  private final Gson gson = new Gson();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    try (PrintWriter out = resp.getWriter()) {
      var res = negocio.listarRoles(); // { data: [...] }
      out.print(gson.toJson(res));
    } catch (Exception e) { error(resp, e); }
  }

  /* helpers */
  private static void error(HttpServletResponse resp, Exception e) throws IOException {
    resp.setStatus(500);
    String m = (e.getMessage()==null? e.toString(): e.getMessage()).replace("\"","\\\"");
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ m +"\"}");
  }
}
