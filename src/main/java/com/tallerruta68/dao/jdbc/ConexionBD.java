package com.tallerruta68.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión a MySQL mediante JDBC.
 * Ajusta usuario y contraseña aquí, o define las variables de entorno DB_USER y DB_PASSWORD.
 */
public final class ConexionBD {

    private static final String URL = valor("DB_URL",
            "jdbc:mysql://localhost:3306/taller_ruta68?allowPublicKeyRetrieval=true&connectTimeout=5000");
    private static final String USUARIO = valor("DB_USER", "root");
    private static final String CLAVE = valor("DB_PASSWORD", "root");

    private ConexionBD() {
    }

    private static String valor(String variable, String porDefecto) {
        String entorno = System.getenv(variable);
        return (entorno == null || entorno.isBlank()) ? porDefecto : entorno;
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Deshace una transacción sin lanzar errores (se usa dentro de un catch). */
    public static void deshacer(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException ignorado) {
            // la conexión se cierra de todas formas
        }
    }
}
