package com.pss.backend.database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pss.backend.database.entity.Producto;

@Repository 
public interface ProductoRepository extends JpaRepository<Producto, Long>{
    
    Optional<Producto> findByNombre(String nombre);

    List<Producto> findByCategoriaId(Long id);

    List<Producto> findByEnSubastaTrue();

    List<Producto> findByVendedorId(Long id);
}
