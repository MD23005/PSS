package dam.project.pss.comprador_backend.dto;

import java.math.BigDecimal;

public class SubastaResponse {

    private Long id;
    private Long vendedorId;
    private Long productoId;

    private String productoNombre;
    private String productoDescripcion;
    private String imagenUrl;

    private BigDecimal precioInicial;
    private BigDecimal precioActual;

    private String fechaHoraInicio;
    private String fechaHoraFinalizacion;
    private String estado;

    public Long getId() {
        return id;
    }

    public Long getVendedorId() {
        return vendedorId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public String getProductoDescripcion() {
        return productoDescripcion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public BigDecimal getPrecioInicial() {
        return precioInicial;
    }

    public BigDecimal getPrecioActual() {
        return precioActual;
    }

    public String getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public String getFechaHoraFinalizacion() {
        return fechaHoraFinalizacion;
    }

    public String getEstado() {
        return estado;
    }
}