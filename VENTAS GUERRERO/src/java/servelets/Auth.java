package servelets;

import capaEntidad.Usuario;
import capaNegocio.AuthNegocio;
import capaNegocio.AuthNegocio.LoginResult;
import capaNegocio.AuthNegocio.LoginStatus;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

@WebServlet(name = "Auth", urlPatterns = {"/login", "/logout"})
public class Auth extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private static final String HOME_PATH = "/index.html";

    private final AuthNegocio auth = new AuthNegocio();

    // =========================================================
    // GET
    // =========================================================
    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();

        switch (path) {

            // -------------------------------------------------
            // Mostrar login
            // -------------------------------------------------
            case "/login": {

                HttpSession ses = req.getSession(false);

                // Si ya existe una sesión activa, vuelve al sistema
                if (ses != null && ses.getAttribute("userId") != null) {

                    String target =
                            resolveNext(req.getParameter("next"), req);

                    resp.sendRedirect(target);
                    return;
                }

                // Si no existe sesión, mostrar login.jsp
                req.getRequestDispatcher(LOGIN_VIEW)
                        .forward(req, resp);

                return;
            }

            // -------------------------------------------------
            // Cerrar sesión
            // -------------------------------------------------
            case "/logout": {

                HttpSession ses = req.getSession(false);

                if (ses != null) {
                    ses.invalidate();
                }

                // Evitar que el navegador conserve páginas anteriores
                resp.setHeader(
                        "Cache-Control",
                        "no-cache, no-store, must-revalidate"
                );

                resp.setHeader("Pragma", "no-cache");
                resp.setDateHeader("Expires", 0L);

                // Después de cerrar sesión volvemos al catálogo
                resp.sendRedirect(
                        req.getContextPath() + HOME_PATH
                );

                return;
            }

            default:
                resp.sendError(
                        HttpServletResponse.SC_NOT_FOUND
                );
        }
    }


    // =========================================================
    // POST LOGIN
    // =========================================================
    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        // -----------------------------------------------------
        // Leer datos enviados desde login.jsp o desde index.html
        // -----------------------------------------------------
        String user = trimOrNull(
                req.getParameter("usuario")
        );

        String pass = req.getParameter("password");

        if (pass != null) {
            pass = pass.trim();
        }

        boolean ajax = isAjax(req);


        // -----------------------------------------------------
        // Validaciones básicas
        // -----------------------------------------------------
        if (user == null || user.isBlank()) {

            returnAuthError(
                    req,
                    resp,
                    ajax,
                    "Ingresa un usuario."
            );

            return;
        }

        if (pass == null || pass.isBlank()) {

            returnAuthError(
                    req,
                    resp,
                    ajax,
                    "Ingresa la contraseña."
            );

            return;
        }


        // -----------------------------------------------------
        // Autenticación real contra la base de datos
        // -----------------------------------------------------
        LoginResult resultado =
                auth.login(user, pass);


        // =====================================================
        // LOGIN CORRECTO
        // =====================================================
        if (resultado.getStatus() == LoginStatus.OK) {

            Usuario usuario = resultado.getUsuario();

            // Crear nueva sesión
            HttpSession ses = req.getSession(true);

            // Seguridad adicional:
            // cambia el ID de sesión después del login
            try {
                req.changeSessionId();
            } catch (IllegalStateException ignored) {
            }


            // -------------------------------------------------
            // Datos principales del usuario
            // -------------------------------------------------
            ses.setAttribute(
                    "userId",
                    usuario.getIdUsuario()
            );

            ses.setAttribute(
                    "userName",
                    usuario.getNombreUsuario()
            );


            // -------------------------------------------------
            // Roles registrados en BD
            // -------------------------------------------------
            Set<String> roles = usuario.getRoles();

            ses.setAttribute(
                    "roles",
                    roles
            );


            // -------------------------------------------------
            // Identificación de roles
            // -------------------------------------------------
            boolean isAdmin =
                    roles != null &&
                    roles.contains("ADMIN");

            boolean isTrabajador =
                    roles != null &&
                    (
                        roles.contains("TRABAJADOR")
                        || roles.contains("OPERARIO")
                        || roles.contains("CAJERO")
                    );


            ses.setAttribute(
                    "isAdmin",
                    isAdmin
            );

            ses.setAttribute(
                    "isTrabajador",
                    isTrabajador
            );


            // -------------------------------------------------
            // Evitar caché de páginas con sesión
            // -------------------------------------------------
            resp.setHeader(
                    "Cache-Control",
                    "no-cache, no-store, must-revalidate"
            );

            resp.setHeader(
                    "Pragma",
                    "no-cache"
            );

            resp.setDateHeader(
                    "Expires",
                    0L
            );


            // -------------------------------------------------
            // Ruta de destino
            // -------------------------------------------------
            String target =
                    resolveNext(
                            req.getParameter("next"),
                            req
                    );


            // -------------------------------------------------
            // Si viene del modal de index.html
            // devolver JSON
            // -------------------------------------------------
            if (ajax) {

                resp.setStatus(
                        HttpServletResponse.SC_OK
                );

                resp.setContentType(
                        "application/json;charset=UTF-8"
                );

                resp.getWriter().write(
                        "{"
                        + "\"ok\":true,"
                        + "\"usuario\":\""
                        + jsonEscape(usuario.getNombreUsuario())
                        + "\","
                        + "\"isAdmin\":"
                        + isAdmin
                        + ","
                        + "\"isTrabajador\":"
                        + isTrabajador
                        + ","
                        + "\"redirect\":\""
                        + jsonEscape(target)
                        + "\""
                        + "}"
                );

            } else {

                // Login tradicional desde login.jsp
                resp.sendRedirect(target);
            }

            return;
        }


        // =====================================================
        // LOGIN INCORRECTO
        // =====================================================

        String mensaje;

        switch (resultado.getStatus()) {

            case USUARIO_NO_EXISTE:
                mensaje = "El usuario no existe.";
                break;

            case USUARIO_INACTIVO:
                mensaje = "El usuario está inactivo.";
                break;

            case PASSWORD_INCORRECTO:
                mensaje = "La contraseña es incorrecta.";
                break;

            default:
                mensaje = "No se pudo iniciar sesión.";
                break;
        }


        returnAuthError(
                req,
                resp,
                ajax,
                mensaje
        );
    }


    // =========================================================
    // Detectar login AJAX
    // =========================================================
    private boolean isAjax(HttpServletRequest req) {

        String requestedWith =
                req.getHeader("X-Requested-With");

        String accept =
                req.getHeader("Accept");

        return
                "XMLHttpRequest".equalsIgnoreCase(
                        requestedWith
                )
                ||
                (
                    accept != null
                    &&
                    accept.contains(
                            "application/json"
                    )
                );
    }


    // =========================================================
    // Resolver ruta después de iniciar sesión
    // =========================================================
    private String resolveNext(
            String next,
            HttpServletRequest req
    ) {

        if (
            next != null
            &&
            !next.isBlank()
        ) {

            // Ya contiene el contexto de la aplicación
            if (
                next.startsWith(
                        req.getContextPath()
                )
            ) {
                return next;
            }

            // Ruta relativa interna
            if (next.startsWith("/")) {

                return
                        req.getContextPath()
                        +
                        next;
            }
        }

        return
                req.getContextPath()
                +
                HOME_PATH;
    }


    // =========================================================
    // Enviar error según el tipo de login
    // =========================================================
    private void returnAuthError(
            HttpServletRequest req,
            HttpServletResponse resp,
            boolean ajax,
            String mensaje
    ) throws ServletException, IOException {

        if (ajax) {

            resp.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            resp.setContentType(
                    "application/json;charset=UTF-8"
            );

            resp.getWriter().write(
                    "{"
                    + "\"ok\":false,"
                    + "\"error\":\""
                    + jsonEscape(mensaje)
                    + "\""
                    + "}"
            );

        } else {

            req.setAttribute(
                    "error",
                    mensaje
            );

            req.getRequestDispatcher(
                    LOGIN_VIEW
            ).forward(
                    req,
                    resp
            );
        }
    }


    // =========================================================
    // Limpiar valores
    // =========================================================
    private String trimOrNull(String texto) {

        if (texto == null) {
            return null;
        }

        return texto.trim();
    }


    // =========================================================
    // Escapar texto para JSON
    // =========================================================
    private String jsonEscape(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
