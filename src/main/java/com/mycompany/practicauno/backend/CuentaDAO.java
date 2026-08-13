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
public class CuentaDAO {

    private static final String BUSCAR_MESA_DISPONIBLE =
            "SELECT numero FROM mesa WHERE numero = ? AND estado = 'LIBRE' FOR UPDATE";

    private static final String OCUPAR_MESA =
            "UPDATE mesa SET estado = 'OCUPADA' WHERE numero = ?";

    private static final String LIBERAR_MESA =
            "UPDATE mesa SET estado = 'LIBRE' WHERE numero = ?";

    private static final String INSERTAR_CUENTA =
            "INSERT INTO cuenta (numero_mesa, dpi_mesero, fecha_hora_apertura) "
            + "VALUES (?, ?, NOW())";

    private static final String LISTAR_CUENTAS =
            "SELECT c.codigo, c.numero_mesa, e.nombre_completo, c.fecha_hora_apertura, c.total, c.estado "
            + "FROM cuenta c JOIN empleado e ON e.dpi = c.dpi_mesero "
            + "WHERE c.estado = 'ABIERTA' "
            + "ORDER BY c.codigo DESC";

    private static final String LISTAR_DETALLE =
            "SELECT d.codigo_producto, p.nombre, d.cantidad, d.subtotal "
            + "FROM detalle_cuenta d JOIN producto p ON p.codigo = d.codigo_producto "
            + "WHERE d.codigo_cuenta = ?";

    private static final String BUSCAR_PRECIO_PRODUCTO =
            "SELECT precio FROM producto WHERE codigo = ?";

    private static final String LISTAR_RECETA =
            "SELECT r.codigo_insumo, i.nombre, r.cantidad "
            + "FROM receta r JOIN insumo i ON i.codigo = r.codigo_insumo "
            + "WHERE r.codigo_producto = ?";

    private static final String BUSCAR_STOCK_INSUMO =
            "SELECT stock FROM insumo WHERE codigo = ?";

    private static final String DESCONTAR_STOCK =
            "UPDATE insumo SET stock = stock - ? WHERE codigo = ?";

    private static final String INSERTAR_DETALLE =
            "INSERT INTO detalle_cuenta (codigo_cuenta, codigo_producto, cantidad, subtotal) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SUMAR_TOTAL =
            "UPDATE cuenta SET total = total + ? WHERE codigo = ?";

    private static final String MARCAR_PAGADA =
            "UPDATE cuenta SET estado = 'PAGADA', fecha_hora_cierre = NOW(), "
            + "propina = ?, total = total + ? WHERE codigo = ? AND estado = 'ABIERTA'";

    private static final String BUSCAR_MESA_DE_CUENTA =
            "SELECT numero_mesa FROM cuenta WHERE codigo = ?";

    private static final String LISTAR_MESAS_LIBRES =
            "SELECT numero, capacidad FROM mesa WHERE estado = 'LIBRE' ORDER BY numero";

    private static final String LISTAR_MESEROS =
            "SELECT dpi FROM empleado WHERE estado = TRUE AND rol = 'MESERO' ORDER BY nombre_completo";

    public List<String[]> listarMesasLibres() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_MESAS_LIBRES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("numero"),
                    rs.getString("capacidad")
                });
            }
        }
        return resultado;
    }

    public List<String[]> listarMeseros() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_MESEROS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("dpi")
                });
            }
        }
        return resultado;
    }

    public int abrirCuenta(int numeroMesa, String dpiMesero) throws SQLException {
        Connection conexion = Conexion.obtener();
        try {
            conexion.setAutoCommit(false);

            try (PreparedStatement psMesa = conexion.prepareStatement(BUSCAR_MESA_DISPONIBLE)) {
                psMesa.setInt(1, numeroMesa);
                try (ResultSet rs = psMesa.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("La mesa " + numeroMesa + " no está disponible.");
                    }
                }
            }

            try (PreparedStatement psOcupar = conexion.prepareStatement(OCUPAR_MESA)) {
                psOcupar.setInt(1, numeroMesa);
                psOcupar.executeUpdate();
            }

            int codigoCuenta;
            try (PreparedStatement psInsertar = conexion.prepareStatement(INSERTAR_CUENTA,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                psInsertar.setInt(1, numeroMesa);
                psInsertar.setString(2, dpiMesero);
                psInsertar.executeUpdate();
                try (ResultSet rs = psInsertar.getGeneratedKeys()) {
                    if (rs.next()) {
                        codigoCuenta = rs.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el código de la cuenta.");
                    }
                }
            }
            conexion.commit();
            return codigoCuenta;
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.close();
        }
    }

    public List<String[]> listarCuentas() throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_CUENTAS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new String[]{
                    rs.getString("codigo"),
                    rs.getString("numero_mesa"),
                    rs.getString("nombre_completo"),
                    rs.getString("fecha_hora_apertura"),
                    rs.getString("total"),
                    rs.getString("estado")
                });
            }
        }
        return resultado;
    }

    public List<String[]> listarDetalle(int codigoCuenta) throws SQLException {
        List<String[]> resultado = new ArrayList<>();
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(LISTAR_DETALLE)) {
            ps.setInt(1, codigoCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new String[]{
                        rs.getString("codigo_producto"),
                        rs.getString("nombre"),
                        rs.getString("cantidad"),
                        rs.getString("subtotal")
                    });
                }
            }
        }
        return resultado;
    }

    public void agregarProducto(int codigoCuenta, int codigoProducto, int cantidad) throws SQLException {
        Connection conexion = Conexion.obtener();
        try {
            conexion.setAutoCommit(false);

            double precio;
            try (PreparedStatement psPrecio = conexion.prepareStatement(BUSCAR_PRECIO_PRODUCTO)) {
                psPrecio.setInt(1, codigoProducto);
                try (ResultSet rs = psPrecio.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El producto no existe.");
                    }
                    precio = rs.getDouble("precio");
                }
            }

            List<String[]> receta = new ArrayList<>();
            try (PreparedStatement psReceta = conexion.prepareStatement(LISTAR_RECETA)) {
                psReceta.setInt(1, codigoProducto);
                try (ResultSet rs = psReceta.executeQuery()) {
                    while (rs.next()) {
                        receta.add(new String[]{
                            rs.getString("codigo_insumo"),
                            rs.getString("nombre"),
                            rs.getString("cantidad")
                        });
                    }
                }
            }

            for (String[] insumo : receta) {
                int codigoInsumo = Integer.parseInt(insumo[0]);
                double requerido = Double.parseDouble(insumo[2]) * cantidad;
                try (PreparedStatement psStock = conexion.prepareStatement(BUSCAR_STOCK_INSUMO)) {
                    psStock.setInt(1, codigoInsumo);
                    try (ResultSet rs = psStock.executeQuery()) {
                        if (rs.next() && rs.getDouble("stock") < requerido) {
                            throw new SQLException("Stock insuficiente de "
                                    + insumo[1] + " (se requieren " + requerido + ").");
                        }
                    }
                }
            }

            try (PreparedStatement psDescuento = conexion.prepareStatement(DESCONTAR_STOCK)) {
                for (String[] insumo : receta) {
                    int codigoInsumo = Integer.parseInt(insumo[0]);
                    double requerido = Double.parseDouble(insumo[2]) * cantidad;
                    psDescuento.setDouble(1, requerido);
                    psDescuento.setInt(2, codigoInsumo);
                    psDescuento.executeUpdate();
                }
            }

            double subtotal = precio * cantidad;
            try (PreparedStatement psDetalle = conexion.prepareStatement(INSERTAR_DETALLE)) {
                psDetalle.setInt(1, codigoCuenta);
                psDetalle.setInt(2, codigoProducto);
                psDetalle.setInt(3, cantidad);
                psDetalle.setDouble(4, subtotal);
                psDetalle.executeUpdate();
            }

            try (PreparedStatement psTotal = conexion.prepareStatement(SUMAR_TOTAL)) {
                psTotal.setDouble(1, subtotal);
                psTotal.setInt(2, codigoCuenta);
                psTotal.executeUpdate();
            }

            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.close();
        }
    }

    public void pagarCuenta(int codigoCuenta, double propina) throws SQLException {
        Connection conexion = Conexion.obtener();
        try {
            conexion.setAutoCommit(false);

            int numeroMesa;
            try (PreparedStatement psMesa = conexion.prepareStatement(BUSCAR_MESA_DE_CUENTA)) {
                psMesa.setInt(1, codigoCuenta);
                try (ResultSet rs = psMesa.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("La cuenta no existe.");
                    }
                    numeroMesa = rs.getInt("numero_mesa");
                }
            }

            try (PreparedStatement psPagar = conexion.prepareStatement(MARCAR_PAGADA)) {
                psPagar.setDouble(1, propina);
                psPagar.setDouble(2, propina);
                psPagar.setInt(3, codigoCuenta);
                if (psPagar.executeUpdate() == 0) {
                    throw new SQLException("La cuenta ya se encuentra pagada.");
                }
            }

            try (PreparedStatement psLiberar = conexion.prepareStatement(LIBERAR_MESA)) {
                psLiberar.setInt(1, numeroMesa);
                psLiberar.executeUpdate();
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