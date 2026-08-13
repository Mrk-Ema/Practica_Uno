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
public class MesaDAO {

    private static final String INSERTAR =
            "INSERT INTO mesa (numero, capacidad, estado) VALUES (?, ?, 'LIBRE')";

    private static final String LISTAR =
            "SELECT numero, capacidad, estado FROM mesa ORDER BY numero";

    private static final String ACTUALIZAR =
            "UPDATE mesa SET numero = ?, capacidad = ? WHERE numero = ?";

    private static final String CAMBIAR_ESTADO =
            "UPDATE mesa SET estado = ? WHERE numero = ?";

    private static final String ELIMINAR =
            "DELETE FROM mesa WHERE numero = ?";

    public void insertar(int numero, int capacidad) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(INSERTAR)) {
            ps.setInt(1, numero);
            ps.setInt(2, capacidad);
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
                    rs.getString("numero"),
                    rs.getString("capacidad"),
                    rs.getString("estado")
                });
            }
        }
        return resultado;
    }

    public void actualizar(int numero, int numeroNuevo, int capacidad) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ACTUALIZAR)) {
            ps.setInt(1, numeroNuevo);
            ps.setInt(2, capacidad);
            ps.setInt(3, numero);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int numero, String estado) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, numero);
            ps.executeUpdate();
        }
    }

    public void eliminar(int numero) throws SQLException {
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(ELIMINAR)) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }
}