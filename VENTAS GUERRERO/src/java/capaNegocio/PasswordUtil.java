package capaNegocio;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(10));
    }
    public static boolean check(String plain, String hash) {
        return BCrypt.checkpw(plain, hash);
    }
    
    public static void main(String[] args) {
    System.out.println("admin  -> " + hash("admin123"));   // cambia si quieres otra clave
    System.out.println("operario -> " + hash("caja123"));
    }
}

