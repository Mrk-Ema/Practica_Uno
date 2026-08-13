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
            "INSERT INTO producto (nombre, categoria, precio, foto) VALUES (?, ?, ?, ?)";

    private static final String LISTAR =
            "SELECT codigo, nombre, categoria, precio FROM producto";

    private static final String LISTAR_CON_FOTO =
            "SELECT codigo, nombre, categoria, precio, foto FROM producto";

    private static final String ACTUALIZAR =
            "UPDATE producto SET nombre = ?, categoria = ?, precio = ?, foto = ? WHERE codigo = ?";

    private static final String ELIMINAR =
            "DELETE FROM producto WHERE codigo = ?";

    public void insertar(String nombre, String categoria, double precio, byte[] foto) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setDouble(3, precio);
            ps.setBytes(4, foto);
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

    public void actualizar(int codigo, String nombre, String categoria, double precio, byte[] foto) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, nombre);
            ps.setString(2, categoria);
            ps.setDouble(3, precio);
            ps.setBytes(4, foto);
            ps.setInt(5, codigo);
            ps.executeUpdate();
        }
    }

    public List<String[]> listarConFoto() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_CON_FOTO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                byte[] foto = rs.getBytes("foto");
                resultado.add(new String[]{
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("categoria"),
                    rs.getString("precio"),
                    foto != null ? java.util.Base64.getEncoder().encodeToString(foto) : ""
                });
            }
        }
        return resultado;
    }

    public void eliminar(int codigo) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ELIMINAR)) {
            ps.setInt(1, codigo);
            ps.executeUpdate();
        }
    }
}