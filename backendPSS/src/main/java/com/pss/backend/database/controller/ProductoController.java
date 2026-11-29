package com.pss.backend.database.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.pss.backend.database.entity.Producto;
import com.pss.backend.database.service.ProductoService;

@Controller 
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{vendedorId}")
    public ResponseEntity<List<Producto>> listarProductosVendedor(@PathVariable Long vendedorId){
        return ResponseEntity.ok(servicio.listarProductosPorVendedor(vendedorId));
    }

    @GetMapping
    public ResponseEntity<List<Producto>> listarProductosEnSubasta(){
        return ResponseEntity.ok(servicio.listarTodos());
    }

    @GetMapping("/{categoriaId}")
    public ResponseEntity<List<Producto>> listarProductosPorCategoria(@PathVariable Long categoriaId){
        return ResponseEntity.ok(servicio.listarPorCategoria(categoriaId));
    }

    @PostMapping("/agregar")
    public ResponseEntity<Producto> agregarProducto(@RequestBody Producto producto){
        Producto guardado = servicio.crearProducto(producto, producto.getCategoria().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
