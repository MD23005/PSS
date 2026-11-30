package com.pss.backend.database.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OfertaResponse(

    Long id,
    Long subastaId,
    Long compradorId,
    BigDecimal monto,
    LocalDateTime fechaHora

) {}