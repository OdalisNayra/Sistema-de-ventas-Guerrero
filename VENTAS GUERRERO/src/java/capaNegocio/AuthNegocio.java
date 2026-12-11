package capaNegocio;

import capaDatos.UsuariosDAO;
import capaEntidad.Usuario;
import java.sql.SQLException;
import java.util.Optional;

public class AuthNegocio {

    public enum LoginStatus { OK, USUARIO_NO_EXISTE, USUARIO_INACTIVO, PASSWORD_INCORRECTO }

    public static class LoginResult {
        private final LoginStatus status;
        private final Usuario usuario; // null si falla
        public LoginResult(LoginStatus s, Usuario u) { this.status = s; this.usuario = u; }
        public LoginStatus getStatus() { return status; }
        public Usuario getUsuario() { return usuario; }
    }

    private final UsuariosDAO usuariosDAO = new UsuariosDAO();

    public LoginResult login(String login, String plainPassword) {
    try {
        if (login == null || login.isBlank())
            return new LoginResult(LoginStatus.USUARIO_NO_EXISTE, null);
        if (plainPassword == null)
            return new LoginResult(LoginStatus.PASSWORD_INCORRECTO, null);

        Optional<Usuario> opt = usuariosDAO.findByLogin(login.trim()); // <-- usuario o email
        if (opt.isEmpty()) return new LoginResult(LoginStatus.USUARIO_NO_EXISTE, null);

        Usuario u = opt.get();
        if (!u.isEstado()) return new LoginResult(LoginStatus.USUARIO_INACTIVO, null);

        if (!PasswordUtil.check(plainPassword, u.getHashPassword()))
            return new LoginResult(LoginStatus.PASSWORD_INCORRECTO, null);

        return new LoginResult(LoginStatus.OK, u);
    } catch (SQLException e) {
        throw new RuntimeException("Error autenticando", e);
    }
    }
    
    public static boolean hasRole(Usuario u, String role) {
        return u != null && u.getRoles().contains(role);
    }
}
