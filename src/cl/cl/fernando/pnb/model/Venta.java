package cl.fernando.pnb.model;

import java.time.LocalDateTime;
import java.util.List;

public class Venta {

    private final int id;
    private final List<ItemVenta> items;
    private final int total;
    private final LocalDateTime fecha;

    public Venta(int id, List<ItemVenta> items, int total, LocalDateTime fecha) {
        this.id = id;
        this.items = items;
        this.total = total;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public List<ItemVenta> getItems() {
        return items;
    }

    public int getTotal() {
        return total;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
