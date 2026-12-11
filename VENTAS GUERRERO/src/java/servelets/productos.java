package servelets;

import capaNegocio.ProductosNegocio;
import capaEntidad.Productos;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.util.Optional;

@WebServlet(name="ProductosServlet", urlPatterns={"/api/productos", "/api/productos/*"})
public class productos extends HttpServlet {
  private final ProductosNegocio negocio = new ProductosNegocio();
  private final Gson gson = new Gson();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    String path = req.getPathInfo();

    try (PrintWriter out = resp.getWriter()) {
      // GET /api/productos/{id}
      if (path != null && path.length() > 1) {
        int id = Integer.parseInt(path.substring(1));
        out.print(gson.toJson(negocio.obtenerPorId(id)));
        return;
      }

      // GET /api/productos?q=&categoriaId=&pagina=&tamano=
      String q = req.getParameter("q");
      String cat = Optional.ofNullable(req.getParameter("categoriaId"))
                           .orElse(req.getParameter("cat"));
      Integer categoriaId = parseIntOrNull(cat);

      int page = parseIntOr(Optional.ofNullable(req.getParameter("pagina"))
                                    .orElse(req.getParameter("page")), 1);
      int size = parseIntOr(Optional.ofNullable(req.getParameter("tamano"))
                                    .orElse(req.getParameter("size")), 50);

      var pagina = negocio.listar(q, categoriaId, page, size);
      out.print(gson.toJson(pagina));

    } catch (Exception e) { error(resp, e); }
  }

  // === ACTUALIZADO: acepta __stockInicial ===
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    req.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json;charset=UTF-8");

    try (BufferedReader br = req.getReader();
         PrintWriter out = resp.getWriter()) {

      // Leemos el cuerpo como JSON para poder extraer __stockInicial
      JsonObject obj = JsonParser.parseReader(br).getAsJsonObject();

      // Mapear al POJO Productos (los campos coinciden con tu entidad)
      Productos p = gson.fromJson(obj, Productos.class);

      // Bloque opcional __stockInicial
      ProductosNegocio.StockInicial si = null;
      JsonElement siEl = obj.get("__stockInicial");
      if (siEl != null && siEl.isJsonObject()) {
        si = gson.fromJson(siEl, ProductosNegocio.StockInicial.class);
      }

      // Crear con o sin stock inicial (esto escribe Stock + Inventario en transacción)
      int id = (si == null) ? negocio.crear(p) : negocio.crearConStockInicial(p, si);

      out.print("{\"ok\":true,\"id\":"+id+"}");

    } catch (Exception e) { error(resp, e); }
  }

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

    try (BufferedReader br = req.getReader();
         PrintWriter out = resp.getWriter()) {

      int id = Integer.parseInt(path.substring(1));
      Productos p = gson.fromJson(br, Productos.class);
      negocio.actualizar(id, p);
      out.print("{\"ok\":true}");

    } catch (Exception e) { error(resp, e); }
  }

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
      out.print("{\"ok\":true}");
    } catch (Exception e) { error(resp, e); }
  }

  /* helpers */
  private static Integer parseIntOrNull(String s){ try{ return (s==null||s.isBlank())? null : Integer.parseInt(s); }catch(Exception e){ return null; } }
  private static int parseIntOr(String s, int def){ try{ return (s==null||s.isBlank())? def : Integer.parseInt(s); }catch(Exception e){ return def; } }
  private static void error(HttpServletResponse resp, Exception e) throws IOException {
    resp.setStatus(500);
    String m = (e.getMessage()==null? e.toString(): e.getMessage()).replace("\"","\\\"");
    resp.getWriter().print("{\"ok\":false,\"error\":\""+ m +"\"}");
  }
}
