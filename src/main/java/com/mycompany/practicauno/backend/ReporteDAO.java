package com.mycompany.practicauno.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mrk-ema
 */
public class ReporteDAO {

    private static final String INGRESOS =
            "SELECT c.numero_mesa, e.nombre_completo, c.total, c.fecha_hora_cierre "
            + "FROM cuenta c JOIN empleado e ON e.dpi = c.dpi_mesero "
            + "WHERE c.estado = 'PAGADA'";

    private static final String EGRESOS_NOMINA =
            "SELECT n.fecha_emision, e.nombre_completo, n.monto "
            + "FROM nomina n JOIN empleado e ON e.dpi = n.dpi_empleado "
            + "WHERE n.estado = 'PAGADO'";

    private static final String EGRESOS_COMPRAS =
            "SELECT ci.fecha, i.nombre, ci.costo_total "
            + "FROM compra_insumo ci JOIN insumo i ON i.codigo = ci.codigo_insumo WHERE 1=1";

    private static final String MAS_VENDIDOS_BASE =
            "SELECT p.nombre, SUM(d.cantidad) AS cantidad, SUM(d.subtotal) AS total "
            + "FROM detalle_cuenta d "
            + "JOIN producto p ON p.codigo = d.codigo_producto "
            + "JOIN cuenta c ON c.codigo = d.codigo_cuenta "
            + "WHERE c.estado = 'PAGADA'";
    private static final String MAS_VENDIDOS_GRUPO =
            " GROUP BY p.codigo, p.nombre ORDER BY cantidad DESC, total DESC";

    public String[] resumenFlujoCaja(String desde, String hasta) throws SQLException {
        double ingresos = 0.0;
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INGRESOS + filtroCuenta(desde, hasta));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ingresos += rs.getDouble("total");
            }
        }
        double egresos = 0.0;
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(EGRESOS_NOMINA + filtroNomina(desde, hasta));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                egresos += rs.getDouble("monto");
            }
        }
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(EGRESOS_COMPRAS + filtroCompras(desde, hasta));
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                egresos += rs.getDouble("costo_total");
            }
        }
        double balance = ingresos - egresos;
        return new String[]{
            String.format("%,.2f", ingresos),
            String.format("%,.2f", egresos),
            String.format("%,.2f", balance),
            balance >= 0 ? "GANANCIA" : "PERDIDA"
        };
    }

    public List<String[]> listarIngresos(String desde, String hasta) throws SQLException {
        return ejecutar(INGRESOS + filtroCuenta(desde, hasta), new String[]{"Mesa", "Mesero", "Total", "Cierre"});
    }

    public List<String[]> listarEgresosNomina(String desde, String hasta) throws SQLException {
        return ejecutar(EGRESOS_NOMINA + filtroNomina(desde, hasta), new String[]{"Fecha", "Empleado", "Monto"});
    }

    public List<String[]> listarEgresosCompras(String desde, String hasta) throws SQLException {
        return ejecutar(EGRESOS_COMPRAS + filtroCompras(desde, hasta), new String[]{"Fecha", "Insumo", "Costo"});
    }

    public List<String[]> productosMasVendidos(String desde, String hasta) throws SQLException {
        return ejecutar(MAS_VENDIDOS_BASE + filtroCuenta(desde, hasta) + MAS_VENDIDOS_GRUPO,
                new String[]{"Producto", "Cantidad", "Total"});
    }

    public List<String[]> insumosBajoStock() throws SQLException {
        return new InsumoDAO().listarBajoStock();
    }

    private List<String[]> ejecutar(String sql, String[] encabezados) throws SQLException {
        String[] previos = new String[encabezados.length];
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String[] fila = new String[encabezados.length];
                for (int i = 0; i < encabezados.length; i++) {
                    fila[i] = rs.getString(i + 1);
                }
                resultado.add(fila);
            }
        } catch (SQLException e) {
            System.out.println("SQL: " + sql);
            throw e;
        }
        return resultado;
    }

    private String filtroCuenta(String desde, String hasta) {
        return filtro(desde, hasta, "c.fecha_hora_cierre");
    }

    private String filtroNomina(String desde, String hasta) {
        return filtro(desde, hasta, "n.fecha_emision");
    }

    private String filtroCompras(String desde, String hasta) {
        return filtro(desde, hasta, "ci.fecha");
    }

    private String filtro(String desde, String hasta, String columna) {
        if ((desde == null || desde.isBlank()) && (hasta == null || hasta.isBlank())) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String operador = " AND ";
        if (desde != null && !desde.isBlank()) {
            sb.append(" AND ").append(columna).append(" >= '").append(desde).append(" 00:00:00'");
        }
        if (hasta != null && !hasta.isBlank()) {
            sb.append(operador).append(columna).append(" <= '").append(hasta).append(" 23:59:59'");
        }
        return sb.toString();
    }
}