package capaDatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    // =========================================================
    // DATOS DE CONEXIÓN
    // Railway usa variables de entorno.
    // En local se usan los valores por defecto.
    // =========================================================

    private static final String HOST =
            obtenerVariable("MYSQLHOST", "localhost");

    private static final String PORT =
            obtenerVariable("MYSQLPORT", "3306");

    private static final String DATABASE =
            obtenerVariable("MYSQLDATABASE", "ventas_guerrero");

    private static final String USUARIO =
            obtenerVariable("MYSQLUSER", "root");

    private static final String CLAVE =
            obtenerVariable("MYSQLPASSWORD", "200209");


    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useUnicode=true"
            + "&characterEncoding=UTF-8"
            + "&serverTimezone=America/Lima"
            + "&useSSL=false"
            + "&allowPublicKeyRetrieval=true";


    public static Connection cnn;


    public ConexionBD() {
        cnn = null;
    }


    // =========================================================
    // CONECTAR
    // =========================================================
    public Connection Conectar() {

        try {

            Class.forName(DRIVER);

            cnn = DriverManager.getConnection(
                    URL,
                    USUARIO,
                    CLAVE
            );

            System.out.println(
                    "Conexion a MySQL realizada correctamente."
            );

        } catch (Exception e) {

            System.err.println(
                    "Error de conexion a MySQL: "
                    + e.getMessage()
            );

            cnn = null;
        }

        return cnn;
    }


    // =========================================================
    // DESCONECTAR
    // =========================================================
    public void Desconectar() {

        try {

            if (
                cnn != null
                &&
                !cnn.isClosed()
            ) {

                cnn.close();
            }

        } catch (SQLException e) {

            System.err.println(
                    "Error al cerrar conexion: "
                    + e.getMessage()
            );
        }
    }


    // =========================================================
    // OBTENER VARIABLE DE ENTORNO
    // Si no existe, usa valor local
    // =========================================================
    private static String obtenerVariable(
            String nombre,
            String valorLocal
    ) {

        String valor =
                System.getenv(nombre);

        if (
            valor == null
            ||
            valor.isBlank()
        ) {

            return valorLocal;
        }

        return valor;
    }
}
