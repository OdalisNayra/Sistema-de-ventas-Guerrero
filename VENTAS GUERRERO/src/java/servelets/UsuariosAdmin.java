package servelets;

import capaNegocio.UsuariosNegocio;
import capaEntidad.Usuario;
import capaNegocio.JsonUtil; // ya lo tienes
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name="UsuariosAdmin", urlPatterns={"/admin/usuarios", "/admin/usuarios/*"})
public class UsuariosAdmin extends HttpServlet {

    private final UsuariosNegocio negocio = new UsuariosNegocio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Vista principal (JSP) para ADMIN
        if (req.getPathInfo() == null || "/".equals(req.getPathInfo())) {
            req.getRequestDispatcher("/WEB-INF/views/admin/usuarios.jsp").forward(req, resp);
            return;
        }

        // Data paginada JSON: /admin/usuarios/data?q=&page=1&size=10
        if ("/data".equals(req.getPathInfo())) {
            String q = req.getParameter("q");
            int page = parseInt(req.getParameter("page"), 1);
            int size = parseInt(req.getParameter("size"), 10);
            var pagina = negocio.listar(q, page, size);
            JsonUtil.writeJson(resp, pagina); // tu util para responder JSON
            return;
        }

        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        try {
            switch (action) {
                case "crear" -> {
                    Usuario u = new Usuario();
                    u.setNombreUsuario(req.getParameter("nombreUsuario"));
                    u.setEmail(req.getParameter("email"));
                    boolean activo = !"false".equalsIgnoreCase(req.getParameter("estado"));
                    String passPlain = req.getParameter("password"); // inicial
                    negocio.crear(u, passPlain, req.getParameterValues("roles")); // ["ADMIN","TRABAJADOR"]
                    JsonUtil.ok(resp);
                }
                case "actualizar" -> {
                    int id = Integer.parseInt(req.getParameter("idUsuario"));
                    String email = req.getParameter("email");
                    boolean activo = !"false".equalsIgnoreCase(req.getParameter("estado"));
                    negocio.actualizar(id, email, activo, req.getParameterValues("roles"));
                    JsonUtil.ok(resp);
                }
                case "resetPass" -> {
                    int id = Integer.parseInt(req.getParameter("idUsuario"));
                    String nueva = req.getParameter("nuevaPassword");
                    negocio.resetPassword(id, nueva);
                    JsonUtil.ok(resp);
                }
                case "eliminar" -> {
                    int id = Integer.parseInt(req.getParameter("idUsuario"));
                    negocio.eliminar(id);
                    JsonUtil.ok(resp);
                }
                default -> JsonUtil.error(resp, "Acción no soportada");
            }
        } catch (Exception ex) {
            JsonUtil.error(resp, ex.getMessage());
        }
    }

    private int parseInt(String s, int d) {
        try { return Integer.parseInt(s); } catch (Exception e) { return d; }
    }
}
