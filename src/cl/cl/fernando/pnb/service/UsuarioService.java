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

    // ================= CRUD BÁSICO =================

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
        // Si es usuario nuevo (id == 0), hasheamos la contraseña antes de insertar
        if (usuario.getId() == 0) {
            if (usuario.getPassword() != null &&
                    !PasswordUtils.isSha256Hash(usuario.getPassword())) {
                usuario.setPassword(PasswordUtils.hash(usuario.getPassword()));
            }
            usuarioRepository.insertar(usuario);
        } else {
            // En actualización, si se cambió la contraseña y viene en texto plano,
            // también la hasheamos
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

    // ================= LOGIN AVANZADO =================
    //
    // - Usa hash de contraseña (SHA-256)
    // - Revisa si el usuario está activo (bloqueo)
    // - Registra auditoría en archivo
    // - Maneja roles (lo obtienes desde usuario.getRol())
    // ==================================================

    /**
     * Login que devuelve el Usuario si todo está OK.
     * Si hay problema (no existe, inactivo, contraseña incorrecta) devuelve Optional vacío.
     */
    public Optional<Usuario> login(String username, String plainPassword) {
        Optional<Usuario> maybeUser = usuarioRepository.buscarPorUsername(username);

        if (maybeUser.isEmpty()) {
            AuditLogger.log(username, false, "Usuario no existe");
            return Optional.empty();
        }

        Usuario u = maybeUser.get();

        // 1) Bloqueo por activo = false
        if (!u.isActivo()) {
            AuditLogger.log(username, false, "Usuario inactivo/bloqueado");
            return Optional.empty();
        }

        // 2) Verificación de contraseña (hash o texto plano para transición)
        String storedPassword = u.getPassword();
        boolean ok;

        if (PasswordUtils.isSha256Hash(storedPassword)) {
            // Contraseña ya está hasheada
            ok = PasswordUtils.verify(plainPassword, storedPassword);
        } else {
            // Modo transición: la DB tiene contraseña en texto plano
            ok = storedPassword.equals(plainPassword);
            // Si es correcta, la actualizamos a HASH automáticamente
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

        // 3) Todo OK → audit éxito, rol incluido en el detalle
        AuditLogger.log(username, true, "Login correcto, rol=" + u.getRol());
        return Optional.of(u);
    }

    /**
     * Método de compatibilidad con tu LoginFrame actual.
     * Internamente usa el login avanzado anterior.
     */
    public boolean validarLogin(String username, String plainPassword) {
        return login(username, plainPassword).isPresent();
    }
}
