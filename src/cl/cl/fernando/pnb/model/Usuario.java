package cl.fernando.pnb.model;

public class Usuario {

    private int id;
    private String username;
    private String password;
    private String nombreCompleto;
    private String email;
    private String rol;      // ADMIN / OPERADOR
    private boolean activo;

    public Usuario() {
    }

    // Constructor sin id (para inserts)
    public Usuario(String username, String password, String nombreCompleto,
                   String email, String rol, boolean activo) {
        this(0, username, password, nombreCompleto, email, rol, activo);
    }

    // Constructor completo
    public Usuario(int id, String username, String password, String nombreCompleto,
                   String email, String rol, boolean activo) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.rol = rol;
        this.activo = activo;
    }

    // --- Getters y setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", email='" + email + '\'' +
                ", rol='" + rol + '\'' +
                ", activo=" + activo +
                '}';
    }
}
