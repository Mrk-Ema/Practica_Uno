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
public class RecetaDAO {

    private static final String INSERTAR =
            "INSERT INTO receta (codigo_producto, codigo_insumo, cantidad) VALUES (?, ?, ?)";

    private static final String LISTAR_POR_PRODUCTO =
            "SELECT r.codigo_insumo, i.nombre, r.cantidad, i.unidad "
            + "FROM receta r JOIN insumo i ON i.codigo = r.codigo_insumo "
            + "WHERE r.codigo_producto = ?";

    private static final String ELIMINAR_POR_PRODUCTO =
            "DELETE FROM receta WHERE codigo_producto = ? AND codigo_insumo = ?";

    public void agregarInsumo(int codigoProducto, int codigoInsumo, double cantidad) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setInt(1, codigoProducto);
            ps.setInt(2, codigoInsumo);
            ps.setDouble(3, cantidad);
            ps.executeUpdate();
        }
    }

    public List<String[]> listarPorProducto(int codigoProducto) throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_POR_PRODUCTO)) {
            ps.setInt(1, codigoProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new String[]{
                        rs.getString("codigo_insumo"),
                        rs.getString("nombre"),
                        rs.getString("cantidad"),
                        rs.getString("unidad")
                    });
                }
            }
        }
        return resultado;
    }

    public void quitarInsumo(int codigoProducto, int codigoInsumo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ELIMINAR_POR_PRODUCTO)) {
            ps.setInt(1, codigoProducto);
            ps.setInt(2, codigoInsumo);
            ps.executeUpdate();
        }
    }
}