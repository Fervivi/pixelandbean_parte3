package cl.fernando.pnb.model;

public class ItemVenta {

    private final Producto producto;
    private final int cantidad;
    private final int precioUnitario;

    public ItemVenta(Producto producto, int cantidad, int precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public int getSubtotal() {
        return cantidad * precioUnitario;
    }
}
