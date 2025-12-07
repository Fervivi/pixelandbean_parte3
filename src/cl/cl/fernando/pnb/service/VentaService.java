package cl.fernando.pnb.service;

import cl.fernando.pnb.model.ItemVenta;
import cl.fernando.pnb.model.Venta;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaService {

    private final List<Venta> ventas = new ArrayList<>();
    private int nextId = 1;

    public Venta registrarVenta(List<ItemVenta> items) {
        int total = items.stream()
                .mapToInt(ItemVenta::getSubtotal)
                .sum();
        Venta venta = new Venta(nextId++, items, total, LocalDateTime.now());
        ventas.add(venta);
        return venta;
    }

    public List<Venta> obtenerHistorial() {
        return new ArrayList<>(ventas);
    }
}
