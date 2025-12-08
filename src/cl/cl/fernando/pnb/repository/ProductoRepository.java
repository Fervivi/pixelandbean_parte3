package cl.fernando.pnb.repository;

import cl.fernando.pnb.model.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {

    List<Producto> findAll();

    List<Producto> search(String texto, String categoria);

    Optional<Producto> findById(int id);

    Producto save(Producto producto);   // insert o update

    void deleteById(int id);

    void toggleActivo(int id);

    // NUEVO: para llenar los combos de categorías
    List<String> findDistinctCategorias();
}
