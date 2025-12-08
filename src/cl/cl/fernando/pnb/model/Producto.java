package cl.fernando.pnb.model;

public class Producto {

    private int id;
    private String nombre;
    private String categoria;    // BEBIDA, SNACK, TIEMPO_ARCADE
    private String tipo;         // Ej: "Espresso", "Brownie", "15 minutos"
    private String descripcion;
    private int precio;          // en pesos chilenos
    private boolean activo;

    public Producto() {
    }

    // Constructor completo (con descripción)
    public Producto(int id, String nombre, String categoria,
                    String tipo, String descripcion,
                    int precio, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.activo = activo;
    }

    // Constructor compatible sin descripción (por si lo usas en algún lado)
    public Producto(int id, String nombre, String categoria,
                    String tipo, int precio, boolean activo) {
        this(id, nombre, categoria, tipo, "", precio, activo);
    }

    // Constructor sin id, con descripción (para inserts)
    public Producto(String nombre, String categoria,
                    String tipo, String descripcion,
                    int precio, boolean activo) {
        this(0, nombre, categoria, tipo, descripcion, precio, activo);
    }

    // Constructor sin id ni descripción
    public Producto(String nombre, String categoria,
                    String tipo, int precio, boolean activo) {
        this(0, nombre, categoria, tipo, "", precio, activo);
    }

    // Getters y setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        // Texto pensado para la lista de VENTAS:
        // Ej: "Espresso (BEBIDA - Café) - $1500"
        return nombre + " (" + categoria + " - " + tipo + ") - $" + precio;
    }
}
