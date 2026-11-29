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
    public Producto crearProducto(Producto producto, Long categoriaId){
        Categoria categoria = catRepo.findById(categoriaId).orElseThrow(()-> new IllegalArgumentException("Categoría no encontrada"));

        if(producto.getNombre().isEmpty()){
            throw new IllegalArgumentException("El nombre del producto no debe estar vacío");
        }

        producto.setCategoria(categoria);
        producto.setEn_subasta(false);
        return repo.save(producto);
    }

    @Transactional 
    public void PonerEnSubasta(Long productoId){
        Producto producto = repo.findById(productoId).orElseThrow(() -> new IllegalArgumentException("El producto no se ha encontrado en su catalogo"));

        if(producto.isEn_subasta()){
            throw new IllegalStateException("El producto ya se encuentra en subasta");
        }

        producto.setEn_subasta(true);
        repo.save(producto);
    }

    @Transactional 
    public List<Producto> listarProductosPorVendedor(Long vendedorId){
        List<Producto> productos = repo.findByVendedorId(vendedorId);
        return productos;
    } 

    @Transactional 
    public List<Producto> listarTodos(){
        List<Producto> productos = repo.findByEnSubastaTrue();

        return productos;

    }

    @Transactional 
    public List<Producto> listarPorCategoria(Long categoriaId){
        List<Producto> productos = repo.findByCategoriaId(categoriaId);

        return productos;
    }
    
}
