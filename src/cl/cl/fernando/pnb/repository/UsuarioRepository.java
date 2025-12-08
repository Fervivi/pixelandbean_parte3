package cl.fernando.pnb.repository;

import cl.fernando.pnb.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {

    Optional<Usuario> findById(int id);

    Optional<Usuario> findByUsername(String username);

    List<Usuario> findAll();

    Usuario save(Usuario usuario);  // insert o update

    void deleteById(int id);
}
