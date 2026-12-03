package dam.project.pss.comprador_backend.dto;

import java.math.BigDecimal;

public class CrearOfertaRequest {

    private Long subastaId;
    private BigDecimal monto;

    public CrearOfertaRequest(Long subastaId, BigDecimal monto) {
        this.subastaId = subastaId;
        this.monto = monto;
    }

    public Long getSubastaId() {
        return subastaId;
    }

    public BigDecimal getMonto() {
        return monto;
    }
}