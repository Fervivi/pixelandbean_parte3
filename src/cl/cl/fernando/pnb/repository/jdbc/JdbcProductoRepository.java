package cl.fernando.pnb.repository.jdbc;

import cl.fernando.pnb.db.DatabaseConfig;
import cl.fernando.pnb.model.Producto;
import cl.fernando.pnb.repository.ProductoRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcProductoRepository implements ProductoRepository {

    @Override
    public List<Producto> findAll() {
        String sql = "SELECT id, nombre, categoria, tipo, descripcion, precio, activo FROM producto";
        List<Producto> productos = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                productos.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos", e);
        }
        return productos;
    }

    @Override
    public List<Producto> search(String texto, String categoria) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, nombre, categoria, tipo, descripcion, precio, activo FROM producto WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (texto != null && !texto.isBlank()) {
            sql.append("AND LOWER(nombre) LIKE ? ");
            params.add("%" + texto.toLowerCase() + "%");
        }
        if (categoria != null && !categoria.equalsIgnoreCase("Todos")) {
            sql.append("AND categoria = ? ");
            params.add(categoria);
        }

        List<Producto> productos = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar productos", e);
        }

        return productos;
    }

    @Override
    public Optional<Producto> findById(int id) {
        String sql = "SELECT id, nombre, categoria, tipo, descripcion, precio, activo " +
                "FROM producto WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar producto por id", e);
        }
        return Optional.empty();
    }

    @Override
    public Producto save(Producto p) {
        if (p.getId() == 0) {
            insert(p);
        } else {
            update(p);
        }
        return p;
    }

    private void insert(Producto p) {
        String sql = "INSERT INTO producto " +
                "(nombre, categoria, tipo, descripcion, precio, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, p.getNombre());
            stmt.setString(2, p.getCategoria());
            stmt.setString(3, p.getTipo());
            stmt.setString(4, p.getDescripcion());
            stmt.setBigDecimal(5, BigDecimal.valueOf(p.getPrecio()));
            stmt.setBoolean(6, p.isActivo());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar producto", e);
        }
    }

    private void update(Producto p) {
        String sql = """
            UPDATE producto
            SET nombre = ?, categoria = ?, tipo = ?, descripcion = ?, precio = ?, activo = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNombre());
            stmt.setString(2, p.getCategoria());
            stmt.setString(3, p.getTipo());
            stmt.setString(4, p.getDescripcion());
            stmt.setBigDecimal(5, BigDecimal.valueOf(p.getPrecio()));
            stmt.setBoolean(6, p.isActivo());
            stmt.setInt(7, p.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar producto", e);
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM producto WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar producto", e);
        }
    }

    @Override
    public void toggleActivo(int id) {
        String sql = "UPDATE producto SET activo = NOT activo WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al cambiar estado de producto", e);
        }
    }

    @Override
    public List<String> findDistinctCategorias() {
        String sql = "SELECT DISTINCT categoria FROM producto ORDER BY categoria";
        List<String> categorias = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categorias.add(rs.getString("categoria"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener categorías", e);
        }

        return categorias;
    }

    private Producto mapRow(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getString("tipo"),
                rs.getString("descripcion"),
                rs.getBigDecimal("precio").intValue(),
                rs.getBoolean("activo")
        );
    }
}
