package com.pss.backend.database.service;

import com.pss.backend.database.entity.Subasta;
import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.entity.Producto;
import com.pss.backend.database.entity.EstadoSubasta;

import com.pss.backend.database.repository.SubastaRepository;
import com.pss.backend.database.repository.VendedorRepository;
import com.pss.backend.database.repository.ProductoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubastaService {

    private final SubastaRepository subastaRepository;
    private final VendedorRepository vendedorRepository;
    private final ProductoRepository productoRepository;

    public SubastaService(
            SubastaRepository subastaRepository,
            VendedorRepository vendedorRepository,
            ProductoRepository productoRepository) {

        this.subastaRepository = subastaRepository;
        this.vendedorRepository = vendedorRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public Subasta crearSubasta(
            Long vendedorId,
            Long productoId,
            BigDecimal precioInicial,
            LocalDateTime fechaHoraInicio,
            LocalDateTime fechaHoraFinalizacion) {

        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Vendedor no encontrado"));

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Producto no encontrado"));

        if (precioInicial == null ||
                precioInicial.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El precio inicial debe ser mayor que cero");
        }

        if (fechaHoraInicio == null || fechaHoraFinalizacion == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y finalización son obligatorias");
        }

        if (!fechaHoraFinalizacion.isAfter(fechaHoraInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de finalización debe ser posterior al inicio");
        }

        if (producto.isEnSubasta()) {
            throw new IllegalStateException(
                    "El producto ya se encuentra en subasta");
        }

        LocalDateTime ahora = LocalDateTime.now();

        EstadoSubasta estado;

        if (ahora.isBefore(fechaHoraInicio)) {
            estado = EstadoSubasta.PROGRAMADA;
        } else if (ahora.isBefore(fechaHoraFinalizacion)) {
            estado = EstadoSubasta.ACTIVA;
        } else {
            estado = EstadoSubasta.FINALIZADA;
        }

        Subasta subasta = new Subasta();

        subasta.setVendedor(vendedor);
        subasta.setProducto(producto);
        subasta.setPrecioInicial(precioInicial);
        subasta.setPrecioActual(precioInicial);
        subasta.setFechaHoraInicio(fechaHoraInicio);
        subasta.setFechaHoraFinalizacion(fechaHoraFinalizacion);
        subasta.setEstado(estado);

        producto.setEnSubasta(true);
        productoRepository.save(producto);

        return subastaRepository.save(subasta);
    }

    @Transactional(readOnly = true)
    public List<Subasta> listarSubastas() {
        return subastaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Subasta obtenerSubasta(Long id) {
        return subastaRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Subasta no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Subasta> listarPorVendedor(Long vendedorId) {
        return subastaRepository.findByVendedorId(vendedorId);
    }

    @Transactional(readOnly = true)
    public List<Subasta> listarPorEstado(EstadoSubasta estado) {
        return subastaRepository.findByEstado(estado);
    }

    @Transactional(readOnly = true)
    public List<Subasta> listarPorVendedorYEstado(
            Long vendedorId,
            EstadoSubasta estado) {

        return subastaRepository.findByVendedorIdAndEstado(
                vendedorId, estado);
    }

    @Transactional
    public Subasta cancelarSubasta(Long id) {

        Subasta subasta = subastaRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Subasta no encontrada"));

        if (subasta.getEstado() == EstadoSubasta.FINALIZADA) {
            throw new IllegalStateException(
                    "No se puede cancelar una subasta finalizada");
        }

        if (subasta.getEstado() == EstadoSubasta.CANCELADA) {
            throw new IllegalStateException(
                    "La subasta ya está cancelada");
        }

        subasta.setEstado(EstadoSubasta.CANCELADA);

        Producto producto = subasta.getProducto();
        producto.setEnSubasta(false);
        productoRepository.save(producto);

        return subastaRepository.save(subasta);
    }
}