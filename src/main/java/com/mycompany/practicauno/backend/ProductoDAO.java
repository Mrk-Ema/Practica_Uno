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
public class ProductoDAO {

    private static final String INSERTAR =
            "INSERT INTO producto (nombre, categoria, precio) VALUES (?, ?, ?)";

    private static final String LISTAR =
            "SELECT codigo, nombre, categoria, precio FROM producto";

    private static final String ACTUALIZAR =
            "UPDATE producto SET nombre = ?, categoria = ?, precio = ? WHERE codigo = ?";

    private static final String ELIMINAR =
            "DELETE FROM producto WHERE codigo = ?";

    public void insertar(String nombre, String categoria, double precio) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setDouble(3, precio);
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
                    rs.getString("categoria"),
                    rs.getString("precio")
                });
            }
        }
        return resultado;
    }

    public void actualizar(int codigo, String nombre, String categoria, double precio) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setDouble(3, precio);
            ps.setInt(4, codigo);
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
}