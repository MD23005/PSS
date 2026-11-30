package com.pss.backend.database.service;

import com.pss.backend.database.entity.Oferta;
import com.pss.backend.database.entity.Subasta;
import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.entity.EstadoSubasta;

import com.pss.backend.database.repository.OfertaRepository;
import com.pss.backend.database.repository.CompradorRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OfertaService {

    private final OfertaRepository ofertaRepository;
    private final CompradorRepository compradorRepository;

    public OfertaService(
            OfertaRepository ofertaRepository,
            CompradorRepository compradorRepository) {

        this.ofertaRepository = ofertaRepository;
        this.compradorRepository = compradorRepository;
    }

    // Registrar una oferta
    @Transactional
    public Oferta registrarOferta(
            Long subastaId,
            Long compradorId,
            BigDecimal monto) {

        // Bloquear la subasta para evitar ofertas simultáneas inconsistentes
        Subasta subasta = ofertaRepository.bloquearSubasta(subastaId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Subasta no encontrada"));

        Comprador comprador = compradorRepository.findById(compradorId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Comprador no encontrado"));

        LocalDateTime ahora = LocalDateTime.now();

        // Validar estado
        if (subasta.getEstado() != EstadoSubasta.ACTIVA) {
            throw new IllegalStateException(
                    "La subasta no se encuentra activa");
        }

        // Validar periodo de la subasta
        if (ahora.isBefore(subasta.getFechaHoraInicio())) {
            throw new IllegalStateException(
                    "La subasta todavía no ha comenzado");
        }

        if (!ahora.isBefore(subasta.getFechaHoraFinalizacion())) {
            throw new IllegalStateException(
                    "La subasta ya ha finalizado");
        }

        // Validar monto
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero");
        }

        BigDecimal precioActual = subasta.getPrecioActual();

        if (precioActual == null) {
            precioActual = subasta.getPrecioInicial();
        }

        if (monto.compareTo(precioActual) <= 0) {
            throw new IllegalArgumentException(
                    "La oferta debe superar el precio actual: " + precioActual);
        }

        // Crear oferta
        Oferta oferta = new Oferta();

        oferta.setSubasta(subasta);
        oferta.setComprador(comprador);
        oferta.setMonto(monto);
        oferta.setFechaHora(ahora);

        // Actualizar precio actual de la subasta
        subasta.setPrecioActual(monto);

        // Guardar ambas operaciones en la misma transacción
        ofertaRepository.save(oferta);

        return oferta;
    }

    // Obtener todas las ofertas
    @Transactional(readOnly = true)
    public List<Oferta> listarOfertas() {
        return ofertaRepository.findAll();
    }

    // Obtener una oferta por ID
    @Transactional(readOnly = true)
    public Oferta obtenerOferta(Long id) {
        return ofertaRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Oferta no encontrada"));
    }

    // Obtener el historial de ofertas de una subasta
    @Transactional(readOnly = true)
    public List<Oferta> listarOfertasPorSubasta(Long subastaId) {
        return ofertaRepository
                .findBySubastaIdOrderByFechaHoraDesc(subastaId);
    }

    // Obtener las ofertas realizadas por un comprador
    @Transactional(readOnly = true)
    public List<Oferta> listarOfertasPorComprador(Long compradorId) {
        return ofertaRepository
                .findByCompradorIdOrderByFechaHoraDesc(compradorId);
    }

    // Obtener la oferta más alta de una subasta
    @Transactional(readOnly = true)
    public Optional<Oferta> obtenerOfertaMasAlta(Long subastaId) {
        return ofertaRepository
                .findTopBySubastaIdOrderByMontoDesc(subastaId);
    }

    // Obtener la última oferta realizada
    @Transactional(readOnly = true)
    public Optional<Oferta> obtenerUltimaOferta(Long subastaId) {
        return ofertaRepository
                .findTopBySubastaIdOrderByFechaHoraDesc(subastaId);
    }

    // Obtener las ofertas de un comprador en una subasta
    @Transactional(readOnly = true)
    public List<Oferta> listarOfertasPorCompradorYSubasta(
            Long subastaId,
            Long compradorId) {

        return ofertaRepository
                .findBySubastaIdAndCompradorIdOrderByFechaHoraDesc(
                        subastaId, compradorId);
    }
}