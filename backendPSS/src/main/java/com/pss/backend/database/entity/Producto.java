package com.pss.backend.database.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false)
    private Usuario vendedor;

    @Column(nullable = false)
    private LocalDate fecha_subida;

    @Column(nullable = false)
    private String image_url;

    @Column(nullable = false)
    private boolean enSubasta = false;

    // Constrcutores

    public Producto(Long id, String nombre, String descripcion, Categoria categoria, Usuario vendedor,
            LocalDate fecha_subida, String image_url, boolean enSubasta) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.vendedor = vendedor;
        this.fecha_subida = fecha_subida;
        this.image_url = image_url;
        this.enSubasta = enSubasta;
    }

    public Producto() {
    }

    
    // Setters y getters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getUsuario() {
        return vendedor;
    }

    public void setUsuario(Usuario vendedor) {
        this.vendedor = vendedor;
    }

    public LocalDate getFecha_subida() {
        return fecha_subida;
    }

    public void setFecha_subida(LocalDate fecha_subida) {
        this.fecha_subida = fecha_subida;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public boolean isenSubasta() {
        return enSubasta;
    }

    public void setenSubasta(boolean enSubasta) {
        this.enSubasta = enSubasta;
    }

    
}