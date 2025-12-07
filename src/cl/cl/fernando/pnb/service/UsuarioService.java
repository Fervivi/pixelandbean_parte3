package cl.fernando.pnb.service;

import cl.fernando.pnb.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private final List<Usuario> usuarios = new ArrayList<>();

    public UsuarioService() {
        // Usuario por defecto para login
        usuarios.add(new Usuario(
                "admin",
                "1234",
                "Administrador del sistema",
                "Administrador",
                true
        ));
    }

    public boolean validarLogin(String username, String password) {
        return usuarios.stream()
                .anyMatch(u -> u.isActivo()
                        && u.getUsername().equals(username)
                        && u.getPassword().equals(password));
    }

    public List<Usuario> obtenerTodos() {
        return new ArrayList<>(usuarios);
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarios.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    public void guardar(Usuario usuario) {
        usuarios.removeIf(u -> u.getUsername().equals(usuario.getUsername()));
        usuarios.add(usuario);
    }
}
