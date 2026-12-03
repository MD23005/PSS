package com.pss.backend.database.dto;

import com.pss.backend.database.entity.EstadoSubasta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubastaResponse(
        Long id,
        Long vendedorId,
        Long productoId,
        String productoNombre,
        String productoDescripcion,
        String imagenUrl,
        BigDecimal precioInicial,
        BigDecimal precioActual,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFinalizacion,
        EstadoSubasta estado
) {
}