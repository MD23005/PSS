package com.pss.backend.database.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CrearSubastaRequest(

    @NotNull
    Long vendedorId,

    @NotNull
    Long productoId,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal precioInicial,

    @NotNull
    LocalDateTime fechaHoraInicio,

    @NotNull
    LocalDateTime fechaHoraFinalizacion

) {}
