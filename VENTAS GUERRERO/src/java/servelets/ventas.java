package servelets;

import capaNegocio.VentasNegocio;
import capaEntidad.Usuario;

import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.*;

@WebServlet(name = "ventas", urlPatterns = {"/ventas"})
public class ventas extends HttpServlet {

    private final VentasNegocio ventasNegocio = new VentasNegocio();
    private final Gson gson = new Gson();

    // ---- Helper único para responder JSON ----
    private void sendJson(HttpServletResponse response, Map<String, Object> data)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.print(gson.toJson(data));
        }
    }

    // =========================================
    //  GET /ventas?accion=listar  -> lista de ventas
    // =========================================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String accion = Optional.ofNullable(request.getParameter("accion"))
                                .orElse("listar");

        // Por ahora sólo manejamos "listar"
        if (!"listar".equalsIgnoreCase(accion)) {
            sendJson(response, Map.of(
                    "ok", false,
                    "error", "Acción no soportada"
            ));
            return;
        }

        try {
            // Pedimos a la capa de negocio la lista de ventas
            List<Map<String, Object>> lista = ventasNegocio.listarVentas();

            Map<String, Object> out = new HashMap<>();
            out.put("ok", true);
            out.put("data", lista);

            sendJson(response, out);

        } catch (SQLException ex) {
            ex.printStackTrace();
            sendJson(response, Map.of(
                    "ok", false,
                    "error", "Error de BD: " + ex.getMessage()
            ));
        }
    }

    // =========================================
    //  POST /ventas  -> registrar venta (carrito)
    // =========================================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1) Usuario de sesión (puede ser NULL)
        Integer idUsuario = null;

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object obj = session.getAttribute("usuario");
            if (obj instanceof Usuario) {
                Usuario user = (Usuario) obj;
                idUsuario = user.getIdUsuario();
            }
        }

        // 2) Leer JSON del body
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = request.getReader()) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea);
            }
        }

        try {
            var body = gson.fromJson(sb.toString(), com.google.gson.JsonObject.class);
            double total = body.get("total").getAsDouble();
            var itemsJson = body.getAsJsonArray("items");

            // Método de pago (EFECTIVO por defecto)
            String metodoPago = "EFECTIVO";
            if (body.has("metodoPago") && !body.get("metodoPago").isJsonNull()) {
                metodoPago = body.get("metodoPago").getAsString();
            }

            List<Map<String, Object>> items = new ArrayList<>();

            for (var el : itemsJson) {
                var it = el.getAsJsonObject();
                Map<String, Object> item = new HashMap<>();
                item.put("sku",   it.get("sku").getAsString());
                item.put("price", it.get("price").getAsDouble());
                item.put("qty",   it.get("qty").getAsInt());
                items.add(item);
            }

            // 3) Registrar venta
            long idVenta = ventasNegocio.registrarVentaDesdeCarrito(
                    idUsuario, total, items, metodoPago
            );

            sendJson(response, Map.of(
                    "ok", true,
                    "numVenta", idVenta,
                    "metodoPago", metodoPago
            ));

        } catch (SQLException ex) {
            ex.printStackTrace();
            sendJson(response, Map.of(
                    "ok", false,
                    "error", "Error de BD: " + ex.getMessage()
            ));

        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(response, Map.of(
                    "ok", false,
                    "error", "Error general: " + ex.getMessage()
            ));
        }
    }
}


