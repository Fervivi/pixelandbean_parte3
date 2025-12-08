package cl.fernando.pnb.service;

import cl.fernando.pnb.audit.AuditLogger;
import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.repository.UsuarioRepository;
import cl.fernando.pnb.security.PasswordUtils;

import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }


    public List<Usuario> obtenerTodos() {
        return usuarioRepository.obtenerTodos();
    }

    public Optional<Usuario> buscarPorId(int id) {
        return usuarioRepository.buscarPorId(id);
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.buscarPorUsername(username);
    }

    public void guardar(Usuario usuario) {

        if (usuario.getId() == 0) {
            if (usuario.getPassword() != null &&
                    !PasswordUtils.isSha256Hash(usuario.getPassword())) {
                usuario.setPassword(PasswordUtils.hash(usuario.getPassword()));
            }
            usuarioRepository.insertar(usuario);
        } else {

            if (usuario.getPassword() != null &&
                    !PasswordUtils.isSha256Hash(usuario.getPassword())) {
                usuario.setPassword(PasswordUtils.hash(usuario.getPassword()));
            }
            usuarioRepository.actualizar(usuario);
        }
    }

    public void eliminar(int id) {
        usuarioRepository.eliminar(id);
    }


    public Optional<Usuario> login(String username, String plainPassword) {
        Optional<Usuario> maybeUser = usuarioRepository.buscarPorUsername(username);

        if (maybeUser.isEmpty()) {
            AuditLogger.log(username, false, "Usuario no existe");
            return Optional.empty();
        }

        Usuario u = maybeUser.get();


        if (!u.isActivo()) {
            AuditLogger.log(username, false, "Usuario inactivo/bloqueado");
            return Optional.empty();
        }


        String storedPassword = u.getPassword();
        boolean ok;

        if (PasswordUtils.isSha256Hash(storedPassword)) {

            ok = PasswordUtils.verify(plainPassword, storedPassword);
        } else {

            ok = storedPassword.equals(plainPassword);

            if (ok) {
                String hashed = PasswordUtils.hash(plainPassword);
                u.setPassword(hashed);
                usuarioRepository.actualizar(u);
            }
        }

        if (!ok) {
            AuditLogger.log(username, false, "Contraseña incorrecta");
            return Optional.empty();
        }


        AuditLogger.log(username, true, "Login correcto, rol=" + u.getRol());
        return Optional.of(u);
    }


    public boolean validarLogin(String username, String plainPassword) {
        return login(username, plainPassword).isPresent();
    }
}
