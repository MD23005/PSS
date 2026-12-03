package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Subasta;
import com.pss.backend.database.entity.EstadoSubasta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubastaRepository extends JpaRepository<Subasta, Long> {

    // Buscar subastas de un vendedor
    List<Subasta> findByVendedorId(Long vendedorId);

    // Buscar subastas de un producto
    List<Subasta> findByProductoId(Long productoId);

    // Buscar subastas por estado
    List<Subasta> findByEstado(EstadoSubasta estado);

    // Buscar subastas de un vendedor por estado
    List<Subasta> findByVendedorIdAndEstado(
            Long vendedorId,
            EstadoSubasta estado
    );

    // Buscar una subasta por ID y vendedor
    Optional<Subasta> findByIdAndVendedorId(
            Long id,
            Long vendedorId
    );

    // Obtener todas las subastas ordenadas por fecha de inicio
    List<Subasta> findAllByOrderByFechaHoraInicioDesc();
}