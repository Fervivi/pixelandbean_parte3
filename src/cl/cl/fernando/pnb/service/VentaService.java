package cl.fernando.pnb.service;

import cl.fernando.pnb.model.ItemVenta;
import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.repository.VentaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class VentaService {

    private final VentaRepository ventaRepository;

    public VentaService(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    public Venta registrarVenta(List<ItemVenta> items) {

        int total = items.stream()
                .mapToInt(ItemVenta::getSubtotal)
                .sum();

        Venta venta = new Venta();
        venta.setFechaHora(LocalDateTime.now());
        venta.setUsuarioId(1);          // por ahora usuario fijo (admin)
        venta.setTotal(total);
        venta.setEstado("ACTIVA");
        venta.setObservaciones(null);
        venta.setItems(items);

        return ventaRepository.guardar(venta);
    }

    public List<Venta> obtenerVentasDelDia(LocalDate fecha) {
        return ventaRepository.buscarPorFecha(fecha);
    }

    public List<Venta> obtenerHistorial() {
        return ventaRepository.buscarTodas();
    }

    // 🔹 nuevo: anular venta con motivo
    public void anularVenta(int ventaId, String observaciones) {
        if (observaciones == null || observaciones.isBlank()) {
            observaciones = "Venta anulada desde el sistema";
        }
        ventaRepository.anular(ventaId, observaciones);
    }
}
