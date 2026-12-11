package servelets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebServlet("/api/session")
public class SessionInfo extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession ses = req.getSession(false);

        boolean logged =
                ses != null &&
                ses.getAttribute("userId") != null;

        String userName = "";
        Set<String> roles = null;

        if (logged) {
            userName = String.valueOf(ses.getAttribute("userName"));

            @SuppressWarnings("unchecked")
            Set<String> sessionRoles =
                    (Set<String>) ses.getAttribute("roles");

            roles = sessionRoles;
        }

        boolean isAdmin =
                roles != null &&
                roles.contains("ADMIN");

        boolean isOperario =
                roles != null &&
                (
                    roles.contains("OPERARIO") ||
                    roles.contains("TRABAJADOR") ||
                    roles.contains("CAJERO")
                );

        resp.setContentType("application/json;charset=UTF-8");

        resp.getWriter().write(
            "{"
            + "\"logged\":" + logged + ","
            + "\"userName\":\"" + escape(userName) + "\","
            + "\"isAdmin\":" + isAdmin + ","
            + "\"isOperario\":" + isOperario
            + "}"
        );
    }

    private String escape(String text) {
        if (text == null) return "";

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}