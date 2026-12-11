package servelets;

import capaNegocio.UsuariosNegocio;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.util.*;

@WebServlet(name="UsuariosServlet", urlPatterns={"/api/usuarios", "/api/usuarios/*"})
public class usuarios extends HttpServlet {

  private final UsuariosNegocio negocio = new UsuariosNegocio();
  private final Gson gson = new Gson();

  /* ================= GET ================= */
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    String path = req.getPathInfo();

    try (PrintWriter out = resp.getWriter()) {
      // Detalle: /api/usuarios/{id}
      if (path != null && path.length() > 1) {
        int id = Integer.parseInt(path.substring(1));
        Map<String,Object> det = negocio.detalleConRoles(id); // puede ser null
        if (det == null) {
          resp.setStatus(404);
          out.print("{\"ok\":false,\"error\":\"No encontrado\"}");
          return;
        }
        out.print(gson.toJson(det)); // objeto con Roles:[{Id,Nombre}]
        return;
      }

      // Listado con filtros
      String q = req.getParameter("q");
      Integer rolId = parseIntOrNull(req.getParameter("rolId"));
      String estado = req.getParameter("estado"); // "1" / "0" / null

      int page = parseIntOr(Optional.ofNullable(req.getParameter("pagina"))
                         .orElse(req.getParameter("page")), 1);
      int size = parseIntOr(Optional.ofNullable(req.getParameter("tamano"))
                         .orElse(req.getParameter("size")), 50);

      var pagina = negocio.listarConRoles(q, rolId, estado, page, size); // { data:[...] }
      out.print(gson.toJson(pagina));

    } catch (Exception e) { error(resp, e); }
  }

  /* ================= POST (crear) ================= */
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");

    try (BufferedReader br = req.getReader(); PrintWriter out = resp.getWriter()) {
      JsonObject body = JsonParser.parseReader(br).getAsJsonObject();

      String nombreUsuario = optString(body, "NombreUsuario");
      String email         = body.has("Email") && !body.get("Email").isJsonNull() ? body.get("Email").getAsString() : null;
      boolean estado       = body.has("Estado") ? body.get("Estado").getAsBoolean() : true;
      String password      = optString(body, "Password");

      // RolesIds (obligatorio al menos 1) — bucle clásico
      List<Integer> rolesIds = new ArrayList<>();
      if (body.has("RolesIds") && body.get("RolesIds").isJsonArray()) {
        JsonArray arr = body.get("RolesIds").getAsJsonArray();
        for (int i = 0; i < arr.size(); i++) {
          try { rolesIds.add(arr.get(i).getAsInt()); } catch (Exception ignored) {}
        }
      }

      if (nombreUsuario == null || nombreUsuario.isBlank())
        throw new IllegalArgumentException("NombreUsuario requerido");
      if (password == null || password.length() < 6)
        throw new IllegalArgumentException("Password inválido (mín. 6)");
      if (rolesIds.isEmpty())
        throw new IllegalArgumentException("Debe seleccionar al menos un rol");

      int id = negocio.crear(nombreUsuario, email, estado, password, rolesIds);
      out.print("{\"ok\":true,\"id\":"+id+"}");

    } catch (Exception e) { badRequest(resp, e); }
  }

  /* ================= PUT (actualizar) ================= */
  @Override
  protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");
    String path = req.getPathInfo();

    if (path == null || path.length() <= 1) {
      resp.setStatus(400);
      resp.getWriter().print("{\"ok\":false,\"error\":\"Falta ID\"}");
      return;
    }

    try (BufferedReader br = req.getReader(); PrintWriter out = resp.getWriter()) {
      int id = Integer.parseInt(path.substring(1));
      JsonObject body = JsonParser.parseReader(br).getAsJsonObject();

      String nombreUsuario = body.has("NombreUsuario") ? optString(body, "NombreUsuario") : null;
      String email         = body.has("Email") ? (body.get("Email").isJsonNull()? null : body.get("Email").getAsString()) : null;
      Boolean estado       = body.has("Estado") ? body.get("Estado").getAsBoolean() : null;
      String password      = body.has("Password") ? optString(body, "Password") : null;

      // RolesIds (si llega reemplaza) — bucle clásico
      List<Integer> rolesIds = null;
      if (body.has("RolesIds") && body.get("RolesIds").isJsonArray()) {
        rolesIds = new ArrayList<>();
        JsonArray arr = body.get("RolesIds").getAsJsonArray();
        for (int i = 0; i < arr.size(); i++) {
          try { rolesIds.add(arr.get(i).getAsInt()); } catch (Exception ignored) {}
        }
      }

      negocio.actualizar(id, nombreUsuario, email, estado, password, rolesIds);
      out.print("{\"ok\":true,\"id\":"+id+"}");

    } catch (Exception e) { badRequest(resp, e); }
  }

  /* ================= DELETE ================= */
  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String path = req.getPathInfo();
    if (path == null || path.length() <= 1) {
      resp.setStatus(400);
      resp.getWriter().print("{\"ok\":false,\"error\":\"Falta ID\"}");
      return;
    }
    try (PrintWriter out = resp.getWriter()) {
      int id = Integer.parseInt(path.substring(1));
      negocio.eliminar(id);
      out.print("{\"ok\":true,\"id\":"+id+"}");
    } catch (Exception e) { error(resp, e); }
  }

  /* ============== helpers ============== */
  private static String optString(JsonObject o, String k){
    if (!o.has(k) || o.get(k).isJsonNull()) return null;
    try { return o.get(k).getAsString(); } catch(Exception ex){ return String.valueOf(o.get(k)); }
  }
  private static Integer parseIntOrNull(String s){ try{ return (s==null||s.isBlank())? null : Integer.parseInt(s); }catch(Exception e){ return null; } }
  private static int parseIntOr(String s, int def){ try{ return (s==null||s.isBlank())? def : Integer.parseInt(s);}catch(Exception e){ return def; } }
  private static void error(HttpServletResponse resp, Exception e) throws IOException {
    resp.setStatus(500);
    String m = (e.getMessage()==null? e.toString(): e.getMessage()).replace("\"","\\\"");
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ m +"\"}");
  }
  private static void badRequest(HttpServletResponse resp, Exception e) throws IOException {
    resp.setStatus(400);
    String m = (e.getMessage()==null? e.toString(): e.getMessage()).replace("\"","\\\"");
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ m +"\"}");
  }
}
