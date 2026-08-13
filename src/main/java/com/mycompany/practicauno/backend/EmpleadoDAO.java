package com.mycompany.practicauno.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mrk-ema
 */
public class EmpleadoDAO {

    private static final String INSERTAR =
            "INSERT INTO empleado (dpi, nombre_completo, rol, jornada, salario, fecha_contratacion) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String LISTAR_ACTIVOS =
            "SELECT dpi, nombre_completo, rol, jornada, salario, fecha_contratacion "
            + "FROM empleado WHERE estado = TRUE";

    private static final String DESHABILITAR =
            "UPDATE empleado SET estado = FALSE WHERE dpi = ?";

    private static final String ACTUALIZAR =
            "UPDATE empleado SET nombre_completo = ?, rol = ?, jornada = ?, salario = ? WHERE dpi = ?";

    private static final String CONTAR_DPI =
            "SELECT COUNT(*) FROM empleado WHERE dpi = ?";

    public boolean existe(String dpi) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(CONTAR_DPI)) {
            ps.setString(1, dpi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(String dpi, String nombre, String rol, String jornada,
                         double salario, LocalDate fechaContratacion) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setString(1, dpi);
            ps.setString(2, nombre);
            ps.setString(3, rol);
            ps.setString(4, jornada);
            ps.setDouble(5, salario);
            ps.setDate(6, java.sql.Date.valueOf(fechaContratacion));
            ps.executeUpdate();
        }
    }

    public List<String[]> listarActivos() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("dpi"),
                    rs.getString("nombre_completo"),
                    rs.getString("rol"),
                    rs.getString("jornada"),
                    rs.getString("salario"),
                    rs.getString("fecha_contratacion")
                });
            }
        }
        return resultado;
    }

    public void deshabilitar(String dpi) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(DESHABILITAR)) {
            ps.setString(1, dpi);
            ps.executeUpdate();
        }
    }

    public void actualizar(String dpi, String nombre, String rol, String jornada,
                           double salario) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, nombre);
            ps.setString(2, rol);
            ps.setString(3, jornada);
            ps.setDouble(4, salario);
            ps.setString(5, dpi);
            ps.executeUpdate();
        }
    }
}