package com.pss.backend.database.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.pss.backend.database.entity.Categoria;
import com.pss.backend.database.repository.CategoriaRepository;

import jakarta.transaction.Transactional;

@Service 
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional 
    public Categoria crearCategoria(Categoria categoria, Long id){
        if(categoria.getNombre().isEmpty()){
            throw new IllegalArgumentException("El nombre no debe estar vacío");
        }

        categoria.setIs_active(true);
        return repository.save(categoria);
    }

    @Transactional
    public void eliminarCategoria(Long id){
        Optional<Categoria> opCategoria = repository.findById(id);
        if(!opCategoria.isPresent()){
            throw new IllegalArgumentException("Categoria no encontrada");
        }

        Categoria cat = opCategoria.get();

        cat.setIs_active(false);
        repository.save(cat);
    }
}
