package dam.project.pss.comprador_backend.dto;

import java.math.BigDecimal;

public class OfertaResponse {

    private Long id;
    private Long subastaId;
    private Long compradorId;
    private BigDecimal monto;
    private String fechaHora;

    public Long getId() {
        return id;
    }

    public Long getSubastaId() {
        return subastaId;
    }

    public Long getCompradorId() {
        return compradorId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getFechaHora() {
        return fechaHora;
    }
}