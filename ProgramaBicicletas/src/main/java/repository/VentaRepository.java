package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.Conexion;
import model.Venta;

public class VentaRepository {

    /** Registrar una venta y actualizar stock */
    public boolean registrarVenta(Venta venta) {
        String sqlVenta = "INSERT INTO venta (bicicleta_id, cantidad, precio_venta_unitario, " +
                          "precio_total, cliente_nombre, cliente_telefono, fecha_venta, metodo_pago) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE bicicleta SET stock = stock - ? WHERE id = ? AND stock >= ?";

        Connection conn = null;
        try {
            conn = Conexion.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción

            // 1. Actualizar stock
            PreparedStatement psStock = conn.prepareStatement(sqlStock);
            psStock.setInt(1, venta.getCantidad());
            psStock.setInt(2, venta.getBicicletaId());
            psStock.setInt(3, venta.getCantidad());
            int stockActualizado = psStock.executeUpdate();

            if (stockActualizado == 0) {
                conn.rollback();
                System.out.println("✗ No hay suficiente stock disponible");
                return false;
            }

            // 2. Registrar venta
            PreparedStatement psVenta = conn.prepareStatement(sqlVenta);
            psVenta.setInt(1, venta.getBicicletaId());
            psVenta.setInt(2, venta.getCantidad());
            psVenta.setBigDecimal(3, venta.getPrecioVentaUnitario());
            psVenta.setBigDecimal(4, venta.getPrecioTotal());
            psVenta.setString(5, venta.getClienteNombre());
            psVenta.setString(6, venta.getClienteTelefono());
            psVenta.setTimestamp(7, Timestamp.valueOf(venta.getFechaVenta()));
            psVenta.setString(8, venta.getMetodoPago());
            psVenta.execute();

            conn.commit(); // Confirmar transacción
            System.out.println("✓ Venta registrada exitosamente");
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.err.println("Error al registrar venta: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /** Listar todas las ventas */
    public List<Venta> listarVentas() {
        List<Venta> ventas = new ArrayList<>();
        String sql = "SELECT * FROM venta ORDER BY fecha_venta DESC";

        try (Connection conn = Conexion.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                ventas.add(new Venta(
                    rs.getInt("id"),
                    rs.getInt("bicicleta_id"),
                    rs.getInt("cantidad"),
                    rs.getBigDecimal("precio_venta_unitario"),
                    rs.getBigDecimal("precio_total"),
                    rs.getString("cliente_nombre"),
                    rs.getString("cliente_telefono"),
                    rs.getTimestamp("fecha_venta").toLocalDateTime(),
                    rs.getString("metodo_pago")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ventas;
    }

    /** Obtener ventas de una bicicleta específica */
    public List<Venta> obtenerVentasPorBicicleta(int bicicletaId) {
        List<Venta> ventas = new ArrayList<>();
        String sql = "SELECT * FROM venta WHERE bicicleta_id = ? ORDER BY fecha_venta DESC";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bicicletaId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ventas.add(new Venta(
                    rs.getInt("id"),
                    rs.getInt("bicicleta_id"),
                    rs.getInt("cantidad"),
                    rs.getBigDecimal("precio_venta_unitario"),
                    rs.getBigDecimal("precio_total"),
                    rs.getString("cliente_nombre"),
                    rs.getString("cliente_telefono"),
                    rs.getTimestamp("fecha_venta").toLocalDateTime(),
                    rs.getString("metodo_pago")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ventas;
    }
}