package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Oferta;
import com.pss.backend.database.entity.Subasta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    // Obtener todas las ofertas de una subasta
    List<Oferta> findBySubastaIdOrderByFechaHoraDesc(Long subastaId);

    // Obtener todas las ofertas realizadas por un comprador
    List<Oferta> findByCompradorIdOrderByFechaHoraDesc(Long compradorId);

    // Obtener la oferta más alta de una subasta
    Optional<Oferta> findTopBySubastaIdOrderByMontoDesc(Long subastaId);

    // Obtener la última oferta realizada en una subasta
    Optional<Oferta> findTopBySubastaIdOrderByFechaHoraDesc(Long subastaId);

    // Buscar ofertas de un comprador en una subasta
    List<Oferta> findBySubastaIdAndCompradorIdOrderByFechaHoraDesc(
            Long subastaId,
            Long compradorId
    );

    // Bloquear una subasta durante el registro de una oferta
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Subasta s WHERE s.id = :subastaId")
    Optional<Subasta> bloquearSubasta(
            @Param("subastaId") Long subastaId
    );
}