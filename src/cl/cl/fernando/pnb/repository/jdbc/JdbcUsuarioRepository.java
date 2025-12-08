package cl.fernando.pnb.repository.jdbc;

import cl.fernando.pnb.db.DatabaseConfig;
import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.repository.UsuarioRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUsuarioRepository implements UsuarioRepository {

    // =========================================================
    //  Conexión usando DatabaseConfig (método estático)
    // =========================================================
    private Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }

    // =========================================================
    //  OBTENER TODOS
    // =========================================================
    @Override
    public List<Usuario> obtenerTodos() {
        List<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuario ORDER BY id ASC";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapRow(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return usuarios;
    }

    // =========================================================
    //  BUSCAR POR ID
    // =========================================================
    @Override
    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT * FROM usuario WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    // =========================================================
    //  BUSCAR POR USERNAME
    // =========================================================
    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        String sql = "SELECT * FROM usuario WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    // =========================================================
    //  INSERTAR
    // =========================================================
    @Override
    public void insertar(Usuario usuario) {
        String sql = """
                INSERT INTO usuario (
                    username,
                    password,
                    nombre_completo,
                    email,
                    rol,
                    activo,
                    fecha_creacion,
                    fecha_modificacion
                ) VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())
                """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getNombreCompleto());
            stmt.setString(4, usuario.getEmail());
            stmt.setString(5, usuario.getRol());
            stmt.setBoolean(6, usuario.isActivo());

            stmt.executeUpdate();

            // si quieres capturar el ID autogenerado:
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    //  ACTUALIZAR
    // =========================================================
    @Override
    public void actualizar(Usuario usuario) {
        String sql = """
                UPDATE usuario SET
                    username = ?,
                    password = ?,
                    nombre_completo = ?,
                    email = ?,
                    rol = ?,
                    activo = ?,
                    fecha_modificacion = NOW()
                WHERE id = ?
                """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getNombreCompleto());
            stmt.setString(4, usuario.getEmail());
            stmt.setString(5, usuario.getRol());
            stmt.setBoolean(6, usuario.isActivo());
            stmt.setInt(7, usuario.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    //  ELIMINAR
    // =========================================================
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    //  MAPEADOR ResultSet → Usuario
    // =========================================================
    private Usuario mapRow(ResultSet rs) throws SQLException {
        // Usamos el constructor de 7 parámetros (sin fechas)
        return new Usuario(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nombre_completo"),
                rs.getString("email"),
                rs.getString("rol"),
                rs.getBoolean("activo")
        );
        // Si más adelante quieres setear fechas y tienes setters:
        // usuario.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        // usuario.setFechaModificacion(rs.getTimestamp("fecha_modificacion").toLocalDateTime());
    }
}
