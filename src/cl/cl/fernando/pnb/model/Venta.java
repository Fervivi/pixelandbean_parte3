package cl.fernando.pnb.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venta {

    private int id;
    private LocalDateTime fechaHora;
    private int usuarioId;      // por ahora dejamos 1 (admin)
    private int total;          // en pesos chilenos
    private String estado;      // ACTIVA / ANULADA
    private String observaciones;

    private List<ItemVenta> items = new ArrayList<>();

    public Venta() {
    }

    public Venta(LocalDateTime fechaHora, int usuarioId, int total,
                 String estado, String observaciones, List<ItemVenta> items) {
        this.fechaHora = fechaHora;
        this.usuarioId = usuarioId;
        this.total = total;
        this.estado = estado;
        this.observaciones = observaciones;
        if (items != null) {
            this.items = items;
        }
    }

    // --- Getters y setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<ItemVenta> getItems() {
        return items;
    }

    public void setItems(List<ItemVenta> items) {
        this.items = items;
    }
}
