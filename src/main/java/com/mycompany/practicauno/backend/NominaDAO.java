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
public class NominaDAO {

    private static final String INSERTAR =
            "INSERT INTO nomina (dpi_empleado, fecha_emision, tipo, monto) VALUES (?, ?, ?, ?)";

    private static final String LISTAR =
            "SELECT n.codigo, e.nombre_completo, n.tipo, n.fecha_emision, n.monto, n.estado "
            + "FROM nomina n JOIN empleado e ON e.dpi = n.dpi_empleado "
            + "ORDER BY n.fecha_emision DESC, n.codigo DESC";

    private static final String LISTAR_ACTIVOS =
            "SELECT dpi, salario FROM empleado WHERE estado = TRUE";

    private static final String MARCAR_PAGADA =
            "UPDATE nomina SET estado = 'PAGADO' WHERE codigo = ?";

    private static final String EXISTE_EN_FECHA =
            "SELECT COUNT(*) FROM nomina WHERE dpi_empleado = ? AND tipo = ? AND fecha_emision = ?";

    private static final double PORCENTAJE_QUINCENA = 0.30;
    private static final double PORCENTAJE_FIN_MES = 0.70;

    public List<String[]> listar() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("codigo"),
                    rs.getString("nombre_completo"),
                    rs.getString("tipo"),
                    rs.getString("fecha_emision"),
                    rs.getString("monto"),
                    rs.getString("estado")
                });
            }
        }
        return resultado;
    }

    public int generarPagos() throws SQLException {
        LocalDate hoy = LocalDate.now();
        String tipo = tipoDeCorte(hoy);
        if (tipo == null) {
            return 0;
        }
        int generados = 0;
        try (Connection conexion = Conexion.obtener()) {
            try (PreparedStatement psListar = conexion.prepareStatement(LISTAR_ACTIVOS);
                 ResultSet rs = psListar.executeQuery()) {
                while (rs.next()) {
                    String dpi = rs.getString("dpi");
                    double salario = rs.getDouble("salario");
                    double monto = salario * (tipo.equals("QUINCENA") ? PORCENTAJE_QUINCENA : PORCENTAJE_FIN_MES);
                    double propinas = 0.0;
                    monto += propinas;
                    if (existeEnFecha(conexion, dpi, tipo, hoy)) {
                        continue;
                    }
                    try (PreparedStatement psInsertar = conexion.prepareStatement(INSERTAR)) {
                        psInsertar.setString(1, dpi);
                        psInsertar.setDate(2, java.sql.Date.valueOf(hoy));
                        psInsertar.setString(3, tipo);
                        psInsertar.setDouble(4, monto);
                        psInsertar.executeUpdate();
                        generados++;
                    }
                }
            }
        }
        return generados;
    }

    private static boolean existeEnFecha(Connection conexion, String dpi, String tipo, LocalDate fecha) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(EXISTE_EN_FECHA)) {
            ps.setString(1, dpi);
            ps.setString(2, tipo);
            ps.setDate(3, java.sql.Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private static String tipoDeCorte(LocalDate hoy) {
        int dia = hoy.getDayOfMonth();
        int ultimoDia = hoy.lengthOfMonth();
        if (dia == 15 - 5) {
            return "QUINCENA";
        }
        if (dia == ultimoDia - 5) {
            return "FIN_DE_MES";
        }
        return null;
    }

    public void marcarPagada(int codigo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(MARCAR_PAGADA)) {
            ps.setInt(1, codigo);
            ps.executeUpdate();
        }
    }
}