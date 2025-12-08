package cl.fernando.pnb.repository;

import cl.fernando.pnb.model.Venta;

import java.time.LocalDate;
import java.util.List;

public interface VentaRepository {

    Venta guardar(Venta venta);

    List<Venta> buscarPorFecha(LocalDate fecha);

    List<Venta> buscarTodas();

    // 🔹 nuevo: marcar una venta como ANULADA
    void anular(int ventaId, String observaciones);
}
