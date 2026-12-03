package com.pss.backend.database.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CrearOfertaRequest(

        @NotNull
        Long subastaId,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal monto

) {
}