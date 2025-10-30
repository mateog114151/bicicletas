package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.Conexion;
import model.Bicicleta;

public class BicicletaRepository {

    /** Insertar bicicleta al inventario */
    public void insertarBicicleta(Bicicleta bicicleta) {
        String sql = "INSERT INTO bicicleta (marca, modelo, tipo, color, talla, precio_compra, " +
                     "precio_venta, stock, stock_minimo, fecha_ingreso, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, bicicleta.getMarca());
            ps.setString(2, bicicleta.getModelo());
            ps.setString(3, bicicleta.getTipo());
            ps.setString(4, bicicleta.getColor());
            ps.setString(5, bicicleta.getTalla());
            ps.setBigDecimal(6, bicicleta.getPrecioCompra());
            ps.setBigDecimal(7, bicicleta.getPrecioVenta());
            ps.setInt(8, bicicleta.getStock());
            ps.setInt(9, bicicleta.getStockMinimo());
            ps.setDate(10, Date.valueOf(bicicleta.getFechaIngreso()));
            ps.setString(11, bicicleta.getEstado());
            ps.execute();
            System.out.println("✓ Bicicleta insertada correctamente");
        } catch (Exception e) {
            System.err.println("Error al insertar bicicleta: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Listar todas las bicicletas */
    public List<Bicicleta> listarBicicletas() {
        List<Bicicleta> bicicletas = new ArrayList<>();
        String sql = "SELECT * FROM bicicleta ORDER BY id";

        try (Connection conn = Conexion.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                bicicletas.add(new Bicicleta(
                    rs.getInt("id"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("tipo"),
                    rs.getString("color"),
                    rs.getString("talla"),
                    rs.getBigDecimal("precio_compra"),
                    rs.getBigDecimal("precio_venta"),
                    rs.getInt("stock"),
                    rs.getInt("stock_minimo"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getString("estado")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bicicletas;
    }

    /** Buscar bicicleta por ID */
    public Bicicleta buscarPorId(int id) {
        String sql = "SELECT * FROM bicicleta WHERE id = ?";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Bicicleta(
                    rs.getInt("id"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("tipo"),
                    rs.getString("color"),
                    rs.getString("talla"),
                    rs.getBigDecimal("precio_compra"),
                    rs.getBigDecimal("precio_venta"),
                    rs.getInt("stock"),
                    rs.getInt("stock_minimo"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getString("estado")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Buscar bicicletas por marca */
    public List<Bicicleta> buscarPorMarca(String marca) {
        List<Bicicleta> bicicletas = new ArrayList<>();
        String sql = "SELECT * FROM bicicleta WHERE marca LIKE ? ORDER BY modelo";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + marca + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                bicicletas.add(new Bicicleta(
                    rs.getInt("id"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("tipo"),
                    rs.getString("color"),
                    rs.getString("talla"),
                    rs.getBigDecimal("precio_compra"),
                    rs.getBigDecimal("precio_venta"),
                    rs.getInt("stock"),
                    rs.getInt("stock_minimo"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getString("estado")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bicicletas;
    }

    /** Listar bicicletas con stock bajo */
    public List<Bicicleta> listarStockBajo() {
        List<Bicicleta> bicicletas = new ArrayList<>();
        String sql = "SELECT * FROM bicicleta WHERE stock <= stock_minimo ORDER BY stock ASC";

        try (Connection conn = Conexion.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                bicicletas.add(new Bicicleta(
                    rs.getInt("id"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("tipo"),
                    rs.getString("color"),
                    rs.getString("talla"),
                    rs.getBigDecimal("precio_compra"),
                    rs.getBigDecimal("precio_venta"),
                    rs.getInt("stock"),
                    rs.getInt("stock_minimo"),
                    rs.getDate("fecha_ingreso").toLocalDate(),
                    rs.getString("estado")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bicicletas;
    }

    /** Actualizar stock de bicicleta */
    public boolean actualizarStock(int id, int nuevoStock) {
        String sql = "UPDATE bicicleta SET stock = ? WHERE id = ?";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Editar bicicleta completa */
    public boolean editarBicicleta(int id, Bicicleta bicicleta) {
        String sql = "UPDATE bicicleta SET marca = ?, modelo = ?, tipo = ?, color = ?, talla = ?, " +
                     "precio_compra = ?, precio_venta = ?, stock = ?, stock_minimo = ?, estado = ? " +
                     "WHERE id = ?";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, bicicleta.getMarca());
            ps.setString(2, bicicleta.getModelo());
            ps.setString(3, bicicleta.getTipo());
            ps.setString(4, bicicleta.getColor());
            ps.setString(5, bicicleta.getTalla());
            ps.setBigDecimal(6, bicicleta.getPrecioCompra());
            ps.setBigDecimal(7, bicicleta.getPrecioVenta());
            ps.setInt(8, bicicleta.getStock());
            ps.setInt(9, bicicleta.getStockMinimo());
            ps.setString(10, bicicleta.getEstado());
            ps.setInt(11, id);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Eliminar bicicleta */
    public boolean eliminarBicicleta(int id) {
        String sql = "DELETE FROM bicicleta WHERE id = ?";

        try (Connection conn = Conexion.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}