package servelets;

import capaNegocio.ClientesNegocio;
import capaEntidad.Clientes;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.lang.reflect.Method;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

@WebServlet(urlPatterns={"/api/clientes","/api/clientes/*"})
public class clientes extends HttpServlet {
  private final ClientesNegocio negocio = new ClientesNegocio();
  private final Gson gson = new Gson();

  // ======== GET ========
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");

    final String path = req.getPathInfo();

    try (PrintWriter out = resp.getWriter()) {
      // /api/clientes/{id}
      if (path != null && path.length() > 1) {
        int id = Integer.parseInt(path.substring(1));
        out.print(gson.toJson(negocio.obtenerPorId(id)));
        return;
      }

      // /api/clientes?q=&tipoDocId=&activo=&page=&size=
      String q  = req.getParameter("q");
      Integer tipoDocId = parseIntOrNull(req.getParameter("tipoDocId"));
      Boolean activo = parseBooleanOrNull(req.getParameter("activo")); // nuevo (opcional)
      int page = parseIntOr(Optional.ofNullable(req.getParameter("page")).orElse("1"), 1);
      int size = parseIntOr(Optional.ofNullable(req.getParameter("size")).orElse("50"), 50);

      // Intentar usar listar(q,tipoDocId,activo,page,size); si no existe, caer a listar(q,tipoDocId,page,size)
      try {
        Method m = negocio.getClass().getMethod("listar", String.class, Integer.class, Boolean.class, int.class, int.class);
        Object res = m.invoke(negocio, q, tipoDocId, activo, page, size);
        out.print(gson.toJson(res));
      } catch (NoSuchMethodException nsme) {
        // Compatibilidad con la versión anterior del negocio
        out.print(gson.toJson(negocio.listar(q, tipoDocId, page, size)));
      }

    } catch (Exception e) {
      error(resp, e);
    }
  }

  // ======== POST (crear) ========
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");

    try (BufferedReader br = req.getReader(); PrintWriter out = resp.getWriter()) {
      Clientes c = gson.fromJson(br, Clientes.class);
      int id = negocio.crear(c);
      out.print("{\"ok\":true,\"id\":"+id+"}");
    } catch (Exception e) {
      if (isDuplicate(e)) {
        conflict(resp, "Documento ya registrado");
      } else {
        error(resp, e);
      }
    }
  }

  // ======== PUT (actualizar / inactivar) ========
  @Override
  protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");

    String path = req.getPathInfo();
    if (path == null || path.length() <= 1) {
      badRequest(resp, "Falta ID");
      return;
    }

    try (BufferedReader br = req.getReader(); PrintWriter out = resp.getWriter()) {
      int id = Integer.parseInt(path.substring(1));
      Clientes c = gson.fromJson(br, Clientes.class);
      negocio.actualizar(id, c);
      out.print("{\"ok\":true}");
    } catch (Exception e) {
      if (isDuplicate(e)) {
        conflict(resp, "Documento ya registrado");
      } else {
        error(resp, e);
      }
    }
  }

  // ======== Helpers ========
  private static Integer parseIntOrNull(String s) {
    try { return (s==null || s.isBlank()) ? null : Integer.parseInt(s); }
    catch(Exception e){ return null; }
  }

  // admite "1/0/true/false" (insensible a mayúsculas)
  private static Boolean parseBooleanOrNull(String s) {
    if (s == null || s.isBlank()) return null;
    String v = s.trim().toLowerCase();
    if ("1".equals(v) || "true".equals(v))  return Boolean.TRUE;
    if ("0".equals(v) || "false".equals(v)) return Boolean.FALSE;
    return null;
  }

  private static int parseIntOr(String s, int def) {
    try { return (s==null || s.isBlank()) ? def : Integer.parseInt(s); }
    catch(Exception e){ return def; }
  }

  private static void badRequest(HttpServletResponse resp, String msg) throws IOException {
    resp.setStatus(400);
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ escape(msg) +"\"}");
  }

  private static void conflict(HttpServletResponse resp, String msg) throws IOException {
    resp.setStatus(409);
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ escape(msg) +"\"}");
  }

  private static void error(HttpServletResponse resp, Exception e) throws IOException {
    resp.setStatus(500);
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ escape(msgFromException(e)) +"\"}");
  }

  private static String msgFromException(Exception e){
    String m = (e.getMessage()==null ? e.toString(): e.getMessage());
    return m;
  }

  private static String escape(String s){
    return (s==null? "" : s).replace("\"","\\\"");
  }

  /** Detecta violación de clave única para devolver 409 */
  private static boolean isDuplicate(Throwable t){
    // Recorre causas
    while (t != null) {
      if (t instanceof SQLIntegrityConstraintViolationException) return true;
      // SQLState estándar de violación de restricción
      try {
        var m = t.getClass().getMethod("getSQLState");
        Object state = m.invoke(t);
        if (state!=null && "23000".equals(state.toString())) return true;
      } catch (Exception ignore){}

      String msg = t.getMessage();
      if (msg != null) {
        String mlow = msg.toLowerCase();
        if (mlow.contains("duplicate") || mlow.contains("unique") || mlow.contains("uq_cli_doc"))
          return true;
      }
      t = t.getCause();
    }
    return false;
  }
}


