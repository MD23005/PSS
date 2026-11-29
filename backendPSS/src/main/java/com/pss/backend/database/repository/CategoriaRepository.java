package com.pss.backend.database.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pss.backend.database.entity.Categoria;

@Repository 
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByIsActiveTrue();
}
