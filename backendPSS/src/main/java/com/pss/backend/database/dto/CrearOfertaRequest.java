package com.pss.backend.database.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CrearOfertaRequest(

    @NotNull
    Long subastaId,

    @NotNull
    Long compradorId,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal monto

) {}
