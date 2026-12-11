package servelets;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@WebFilter("/*")
public class SessionFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest req  = (HttpServletRequest) request;
    HttpServletResponse resp = (HttpServletResponse) response;
    String path = req.getServletPath();

    // Rutas públicas: login/logout, estáticos y el endpoint de sesión
    boolean publico =
        path.equals("/login") || path.equals("/logout") || path.equals("/api/session") ||
        path.startsWith("/css/") || path.startsWith("/javascript/") ||
        path.startsWith("/imagenes/") || path.startsWith("/assets/") ||
        path.endsWith(".css") || path.endsWith(".js") ||
        path.endsWith(".png") || path.endsWith(".jpg") ||
        path.endsWith(".jpeg") || path.endsWith(".gif") ||
        path.endsWith(".svg") || path.endsWith(".ico");

    // Cualquier cosa que NO sea público requiere sesión (incluye '/', '/index.html', etc.)
    if (!publico) {
      HttpSession ses = req.getSession(false);
      boolean logged = (ses != null && ses.getAttribute("userId") != null);
      if (!logged) {
        String nextUrl = req.getRequestURI();
        if (req.getQueryString() != null) nextUrl += "?" + req.getQueryString();
        String nextParam = URLEncoder.encode(nextUrl, StandardCharsets.UTF_8.name());
        resp.sendRedirect(req.getContextPath() + "/login?next=" + nextParam);
        return;
      }

      // Además, si es /admin/*, requiere ADMIN
      if (path.startsWith("/admin/")) {
        @SuppressWarnings("unchecked")
        Set<String> roles = (Set<String>) req.getSession().getAttribute("roles");
        if (roles == null || !roles.contains("ADMIN")) {
          resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso restringido a ADMIN");
          return;
        }
      }
    }

    chain.doFilter(request, response);
  }
}
