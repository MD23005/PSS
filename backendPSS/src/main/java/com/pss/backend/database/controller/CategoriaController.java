package com.pss.backend.database.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pss.backend.database.entity.Categoria;
import com.pss.backend.database.service.CategoriaService;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Categoria>> listarCateorias(){
        List<Categoria> categorias = service.listarTodas();
        return ResponseEntity.ok(categorias);
    }

    // Crear categoría
    @PostMapping("/crear/{id}")
    public ResponseEntity<Categoria> crearCategoria(
            @RequestBody Categoria categoria,
            @PathVariable Long id) {

        Categoria nuevaCategoria = service.crearCategoria(categoria, id);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    // Eliminar categoría (borrado lógico)
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {

        service.eliminarCategoria(id);

        return ResponseEntity.noContent().build();
    }
}