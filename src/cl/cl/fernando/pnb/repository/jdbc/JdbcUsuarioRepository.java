package cl.fernando.pnb.repository.jdbc;

import cl.fernando.pnb.db.DatabaseConfig;
import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.repository.UsuarioRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUsuarioRepository implements UsuarioRepository {

    @Override
    public Optional<Usuario> findById(int id) {
        String sql = "SELECT * FROM usuario WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapUsuario(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por ID", e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        String sql = "SELECT * FROM usuario WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapUsuario(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por username", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Usuario> findAll() {
        String sql = "SELECT * FROM usuario ORDER BY id";
        List<Usuario> list = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapUsuario(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar usuarios", e);
        }

        return list;
    }

    @Override
    public Usuario save(Usuario usuario) {
        if (usuario.getId() == 0) {
            return insert(usuario);
        } else {
            return update(usuario);
        }
    }

    private Usuario insert(Usuario u) {
        String sql = "INSERT INTO usuario (username, password, nombre_completo, email, rol, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, u.getUsername());
            stmt.setString(2, u.getPassword());
            stmt.setString(3, u.getNombreCompleto());
            stmt.setString(4, u.getEmail());
            stmt.setString(5, u.getRol());
            stmt.setBoolean(6, u.isActivo());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                u.setId(keys.getInt(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar usuario", e);
        }

        return u;
    }

    private Usuario update(Usuario u) {
        String sql = """
            UPDATE usuario
            SET username=?, password=?, nombre_completo=?, email=?, rol=?, activo=?
            WHERE id=?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, u.getUsername());
            stmt.setString(2, u.getPassword());
            stmt.setString(3, u.getNombreCompleto());
            stmt.setString(4, u.getEmail());
            stmt.setString(5, u.getRol());
            stmt.setBoolean(6, u.isActivo());
            stmt.setInt(7, u.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar usuario", e);
        }

        return u;
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar usuario", e);
        }
    }

    private Usuario mapUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nombre_completo"),
                rs.getString("email"),
                rs.getString("rol"),
                rs.getBoolean("activo")
        );
    }
}
