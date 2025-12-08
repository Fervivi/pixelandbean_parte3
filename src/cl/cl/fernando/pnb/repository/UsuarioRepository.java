package cl.fernando.pnb.repository;

import cl.fernando.pnb.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {

    List<Usuario> obtenerTodos();

    Optional<Usuario> buscarPorId(int id);

    Optional<Usuario> buscarPorUsername(String username);

    void insertar(Usuario usuario);

    void actualizar(Usuario usuario);

    void eliminar(int id);
}
