package cl.fernando.pnb.service;

import cl.fernando.pnb.model.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductoService {

    private final List<Producto> productos = new ArrayList<>();
    private int nextId = 1;

    public ProductoService() {
        // Datos de ejemplo
        crearProducto("Espresso", "Bebestible", "Café", 2500, true);
        crearProducto("Cappuccino", "Bebestible", "Café", 3000, true);
        crearProducto("Latte", "Bebestible", "Café", 3200, true);
        crearProducto("Brownie", "Comida", "Dulce", 2000, true);
        crearProducto("Sandwich", "Comida", "Salado", 3500, true);
        crearProducto("15 min Arcade", "Servicio", "Arcade", 1500, true);
        crearProducto("30 min Arcade", "Servicio", "Arcade", 2500, true);
    }

    private Producto crearProducto(String nombre, String categoria, String tipo,
                                   int precio, boolean activo) {
        Producto p = new Producto(nextId++, nombre, categoria, tipo, precio, activo);
        productos.add(p);
        return p;
    }

    public List<Producto> obtenerTodos() {
        return new ArrayList<>(productos);
    }

    public Optional<Producto> buscarPorId(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst();
    }

    public List<Producto> buscar(String texto, String categoria) {
        String textoLower = texto == null ? "" : texto.toLowerCase();

        return productos.stream()
                .filter(p -> textoLower.isBlank()
                        || p.getNombre().toLowerCase().contains(textoLower))
                .filter(p -> categoria == null
                        || categoria.equalsIgnoreCase("Todos")
                        || p.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toList());
    }

    public Producto guardar(Producto producto) {
        if (producto.getId() == 0) {
            // nuevo
            producto.setId(nextId++);
            productos.add(producto);
        } else {
            // editar
            for (int i = 0; i < productos.size(); i++) {
                if (productos.get(i).getId() == producto.getId()) {
                    productos.set(i, producto);
                    break;
                }
            }
        }
        return producto;
    }

    public void eliminar(int id) {
        productos.removeIf(p -> p.getId() == id);
    }

    public void cambiarEstado(int id) {
        productos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .ifPresent(p -> p.setActivo(!p.isActivo()));
    }

    public List<String> obtenerCategorias() {
        return productos.stream()
                .map(Producto::getCategoria)
                .distinct()
                .collect(Collectors.toList());
    }
}
