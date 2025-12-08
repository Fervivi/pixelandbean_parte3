package cl.fernando.pnb.repository.jdbc;

import cl.fernando.pnb.db.DatabaseConfig;
import cl.fernando.pnb.model.ItemVenta;
import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.repository.VentaRepository;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcVentaRepository implements VentaRepository {

    private final DatabaseConfig databaseConfig;

    public JdbcVentaRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public Venta guardar(Venta venta) {
        String sqlVenta = "INSERT INTO venta " +
                "(fecha_hora, usuario_id, total, estado, observaciones) " +
                "VALUES (?, ?, ?, ?, ?)";

        String sqlDetalle = "INSERT INTO venta_detalle " +
                "(venta_id, producto_id, cantidad, precio_unitario, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {

            conn.setAutoCommit(false);

            LocalDateTime fechaHora = venta.getFechaHora();
            if (fechaHora == null) {
                fechaHora = LocalDateTime.now();
                venta.setFechaHora(fechaHora);
            }

            // --- Insert venta ---
            psVenta.setTimestamp(1, Timestamp.valueOf(fechaHora));
            psVenta.setInt(2, venta.getUsuarioId());
            psVenta.setBigDecimal(3, java.math.BigDecimal.valueOf(venta.getTotal()));
            psVenta.setString(4, venta.getEstado());
            psVenta.setString(5, venta.getObservaciones());
            psVenta.executeUpdate();

            try (ResultSet rs = psVenta.getGeneratedKeys()) {
                if (rs.next()) {
                    venta.setId(rs.getInt(1));
                }
            }

            // --- Insert detalle ---
            for (ItemVenta item : venta.getItems()) {
                psDetalle.setInt(1, venta.getId());
                psDetalle.setInt(2, item.getProducto().getId());
                psDetalle.setInt(3, item.getCantidad());
                psDetalle.setBigDecimal(4, java.math.BigDecimal.valueOf(item.getPrecioUnitario()));
                psDetalle.setBigDecimal(5, java.math.BigDecimal.valueOf(item.getSubtotal()));
                psDetalle.addBatch();
            }

            psDetalle.executeBatch();
            conn.commit();
            return venta;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la venta", e);
        }
    }

    @Override
    public List<Venta> buscarPorFecha(LocalDate fecha) {
        String sql = "SELECT id, fecha_hora, usuario_id, total, estado, observaciones " +
                "FROM venta " +
                "WHERE DATE(fecha_hora) = ? " +
                "ORDER BY fecha_hora DESC";

        List<Venta> ventas = new ArrayList<>();

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapVenta(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar ventas por fecha", e);
        }

        return ventas;
    }

    @Override
    public List<Venta> buscarTodas() {
        String sql = "SELECT id, fecha_hora, usuario_id, total, estado, observaciones " +
                "FROM venta " +
                "ORDER BY fecha_hora DESC";

        List<Venta> ventas = new ArrayList<>();

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ventas.add(mapVenta(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar todas las ventas", e);
        }

        return ventas;
    }

    // 🔹 nuevo: marcar como ANULADA
    @Override
    public void anular(int ventaId, String observaciones) {
        String sql = "UPDATE venta SET estado = ?, observaciones = ? WHERE id = ?";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "ANULADA");
            ps.setString(2, observaciones);
            ps.setInt(3, ventaId);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al anular la venta " + ventaId, e);
        }
    }

    // --- helper ---

    private Venta mapVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));

        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) {
            v.setFechaHora(ts.toLocalDateTime());
        }

        v.setUsuarioId(rs.getInt("usuario_id"));
        v.setTotal(rs.getBigDecimal("total").intValue());
        v.setEstado(rs.getString("estado"));
        v.setObservaciones(rs.getString("observaciones"));
        return v;
    }
}
