package cl.fernando.pnb.service;

import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public boolean validarLogin(String username, String password) {
        return repo.findByUsername(username)
                .filter(u -> u.isActivo() && u.getPassword().equals(password))
                .isPresent();
    }

    public List<Usuario> obtenerTodos() {
        return repo.findAll();
    }

    public Usuario guardar(Usuario usuario) {
        return repo.save(usuario);
    }

    public void eliminar(int id) {
        repo.deleteById(id);
    }

    // 🔵 MÉTODO NUEVO QUE USAN TUS PANELES
    public Optional<Usuario> buscarPorUsername(String username) {
        return repo.findByUsername(username);
    }
}
