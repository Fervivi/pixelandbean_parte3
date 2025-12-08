package cl.fernando.pnb.service;

import cl.fernando.pnb.model.Producto;
import cl.fernando.pnb.repository.ProductoRepository;

import java.util.List;
import java.util.Optional;

public class ProductoService {

    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    public List<Producto> obtenerTodos() {
        return repo.findAll();
    }

    public List<Producto> buscar(String texto, String categoria) {
        return repo.search(texto, categoria);
    }

    public Optional<Producto> buscarPorId(int id) {
        return repo.findById(id);
    }

    public Producto guardar(Producto producto) {
        return repo.save(producto);
    }

    public void eliminar(int id) {
        repo.deleteById(id);
    }

    public void cambiarEstado(int id) {
        repo.toggleActivo(id);
    }

    // 👉 Este es el que te faltaba en ProductosPanel
    public List<String> obtenerCategorias() {
        return repo.findDistinctCategorias();
    }
}
