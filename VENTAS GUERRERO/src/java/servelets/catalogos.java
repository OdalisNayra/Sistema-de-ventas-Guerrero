package servelets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.*;

import com.google.gson.Gson;
import capaDatos.ConexionBD;

@WebServlet(urlPatterns = {
  "/api/categorias",
  "/api/unidades",
  "/api/impuestos",
  "/api/almacenes",
  "/api/tipodocs"   // catálogo para Clientes
})
public class catalogos extends HttpServlet {
  private final Gson gson = new Gson();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setCharacterEncoding("UTF-8");
    resp.setContentType("application/json; charset=UTF-8");
    resp.setHeader("Cache-Control", "no-store"); // quítalo si quieres cachear en prod

    final String path = req.getServletPath();

    try (PrintWriter out = resp.getWriter();
         Connection cn = new ConexionBD().Conectar()) {

      List<Map<String,Object>> data = new ArrayList<>();

      switch (path) {
        case "/api/categorias": {
          String sql = "SELECT IDCategoria, NombreCategoria, Descripcion " +
                       "FROM Categorias ORDER BY NombreCategoria";
          try (PreparedStatement ps = cn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("IDCategoria", rs.getInt(1));
              m.put("NombreCategoria", rs.getString(2));
              m.put("Descripcion", rs.getString(3));
              data.add(m);
            }
          }
        } break;

        case "/api/unidades": {
          String sql = "SELECT Id, Codigo, Nombre, FactorBase " +
                       "FROM UnidadMedida ORDER BY Nombre";
          try (PreparedStatement ps = cn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("Id", rs.getInt(1));
              m.put("Codigo", rs.getString(2));
              m.put("Nombre", rs.getString(3));
              m.put("FactorBase", rs.getBigDecimal(4));
              data.add(m);
            }
          }
        } break;

        case "/api/impuestos": {
          String sql = "SELECT Id, Nombre, Tasa, CodigoSunat " +
                       "FROM Impuesto ORDER BY Nombre";
          try (PreparedStatement ps = cn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("Id", rs.getInt(1));
              m.put("Nombre", rs.getString(2));
              m.put("Tasa", rs.getBigDecimal(3));
              m.put("CodigoSunat", rs.getString(4));
              data.add(m);
            }
          }
        } break;

        case "/api/almacenes": {
          String sql = "SELECT Id, Nombre, Direccion " +
                       "FROM Almacen ORDER BY Nombre";
          try (PreparedStatement ps = cn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("Id", rs.getInt(1));
              m.put("Nombre", rs.getString(2));
              m.put("Direccion", rs.getString(3));
              data.add(m);
            }
          }
        } break;

        case "/api/tipodocs": {
          String sql = "SELECT Id, Codigo, Nombre " +
                       "FROM TipoDocumentoIdentidad ORDER BY Nombre";
          try (PreparedStatement ps = cn.prepareStatement(sql);
               ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("Id", rs.getInt(1));
              m.put("Codigo", rs.getString(2));
              m.put("Nombre", rs.getString(3));
              data.add(m);
            }
          }
        } break;

        default: {
          resp.setStatus(404);
          out.print("{\"ok\":false,\"error\":\"Ruta no encontrada\"}");
          return;
        }
      }

      Map<String,Object> wrap = new HashMap<>();
      wrap.put("data", data);
      out.print(gson.toJson(wrap));

    } catch (Exception e) {
      resp.setStatus(500);
      resp.getWriter().print("{\"ok\":false,\"error\":\""+ safe(e) +"\"}");
      // Opcional: log al server
      e.printStackTrace();
    }
  }

  private static String safe(Exception e){
    String m = (e.getMessage()==null? e.toString(): e.getMessage());
    return m.replace("\"","\\\"");
  }
}

