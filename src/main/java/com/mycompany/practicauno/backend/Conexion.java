package com.mycompany.practicauno.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author mrk-ema
 */
public class Conexion {

    private static final String URL =
            "jdbc:mysql://localhost:3306/javabeans_cafe?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "mrk";
    private static final String CONTRASENA = "scp049";

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
