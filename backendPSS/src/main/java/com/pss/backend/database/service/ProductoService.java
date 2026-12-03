
package com.pss.backend.database.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pss.backend.database.entity.Categoria;
import com.pss.backend.database.entity.Producto;
import com.pss.backend.database.repository.CategoriaRepository;
import com.pss.backend.database.repository.ProductoRepository;

import jakarta.transaction.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository repo;
    private final CategoriaRepository catRepo;

    public ProductoService(ProductoRepository repo, CategoriaRepository catRepo) {
        this.repo = repo;
        this.catRepo = catRepo;
    }

    @Transactional
    public Producto crearProducto(Producto producto, Long categoriaId) {

        Categoria categoria = catRepo.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));

        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no debe estar vacío");
        }

        producto.setCategoria(categoria);
        producto.setEnSubasta(false);

        return repo.save(producto);
    }

    @Transactional
    public void PonerEnSubasta(Long productoId) {

        Producto producto = repo.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto no se ha encontrado en su catálogo"));

        if (producto.isEnSubasta()) {
            throw new IllegalStateException("El producto ya se encuentra en subasta");
        }

        producto.setEnSubasta(true);
        repo.save(producto);
    }

    @Transactional
    public List<Producto> listarProductosPorVendedor(Long vendedorId) {

        return repo.findByVendedorId(vendedorId);
    }

    @Transactional
    public List<Producto> listarTodos() {

        return repo.findByEnSubastaTrue();
    }

    @Transactional
    public List<Producto> listarPorCategoria(Long categoriaId) {

        return repo.findByCategoriaId(categoriaId);
    }
}

