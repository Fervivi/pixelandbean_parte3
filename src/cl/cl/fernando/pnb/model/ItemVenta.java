package cl.fernando.pnb.model;

public class ItemVenta {

    private Producto producto;
    private int cantidad;
    private int precioUnitario; // en pesos chilenos

    public ItemVenta() {
    }

    public ItemVenta(Producto producto, int cantidad, int precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    // --- Getters y setters ---

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(int precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    // Subtotal calculado
    public int getSubtotal() {
        return cantidad * precioUnitario;
    }
}
