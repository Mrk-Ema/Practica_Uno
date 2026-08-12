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
public class InsumoDAO {

    private static final String INSERTAR =
            "INSERT INTO insumo (nombre, unidad, stock, stock_minimo, costo) VALUES (?, ?, ?, ?, ?)";

    private static final String LISTAR =
            "SELECT codigo, nombre, unidad, stock, stock_minimo, costo FROM insumo";

    private static final String ACTUALIZAR =
            "UPDATE insumo SET nombre = ?, unidad = ?, stock = ?, stock_minimo = ?, costo = ? WHERE codigo = ?";

    private static final String ELIMINAR =
            "DELETE FROM insumo WHERE codigo = ?";

    private static final String BAJO_STOCK =
            "SELECT codigo, nombre, stock, stock_minimo, costo FROM insumo WHERE stock <= stock_minimo";

    private static final String INSERTAR_COMPRA =
            "INSERT INTO compra_insumo (codigo_insumo, fecha, cantidad, costo_total) "
            + "VALUES (?, NOW(), ?, ?)";

    private static final String SUMAR_STOCK =
            "UPDATE insumo SET stock = stock + ? WHERE codigo = ?";

    private static final String ACTUALIZAR_COSTO =
            "UPDATE insumo SET costo = ? WHERE codigo = ?";

    public void insertar(String nombre, String unidad, double stock,
                         double stockMinimo, double costo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setString(1, nombre);
            ps.setString(2, unidad);
            ps.setDouble(3, stock);
            ps.setDouble(4, stockMinimo);
            ps.setDouble(5, costo);
            ps.executeUpdate();
        }
    }

    public List<String[]> listar() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("unidad"),
                    rs.getString("stock"),
                    rs.getString("stock_minimo"),
                    rs.getString("costo")
                });
            }
        }
        return resultado;
    }

    public void actualizar(int codigo, String nombre, String unidad, double stock,
                           double stockMinimo, double costo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, nombre);
            ps.setString(2, unidad);
            ps.setDouble(3, stock);
            ps.setDouble(4, stockMinimo);
            ps.setDouble(5, costo);
            ps.setInt(6, codigo);
            ps.executeUpdate();
        }
    }

    public void eliminar(int codigo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ELIMINAR)) {
            ps.setInt(1, codigo);
            ps.executeUpdate();
        }
    }

    public List<String[]> listarBajoStock() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(BAJO_STOCK);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("stock"),
                    rs.getString("stock_minimo"),
                    rs.getString("costo")
                });
            }
        }
        return resultado;
    }

    public void registrarCompra(int codigoInsumo, double cantidad, double costoTotal) throws SQLException {
        Connection conexion = Conexion.obtener();
        try {
            conexion.setAutoCommit(false);

            try (PreparedStatement psCompra = conexion.prepareStatement(INSERTAR_COMPRA)) {
                psCompra.setInt(1, codigoInsumo);
                psCompra.setDouble(2, cantidad);
                psCompra.setDouble(3, costoTotal);
                psCompra.executeUpdate();
            }

            try (PreparedStatement psStock = conexion.prepareStatement(SUMAR_STOCK)) {
                psStock.setDouble(1, cantidad);
                psStock.setInt(2, codigoInsumo);
                psStock.executeUpdate();
            }

            double nuevoCostoUnitario = costoTotal / cantidad;
            try (PreparedStatement psCosto = conexion.prepareStatement(ACTUALIZAR_COSTO)) {
                psCosto.setDouble(1, nuevoCostoUnitario);
                psCosto.setInt(2, codigoInsumo);
                psCosto.executeUpdate();
            }

            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.close();
        }
    }
}