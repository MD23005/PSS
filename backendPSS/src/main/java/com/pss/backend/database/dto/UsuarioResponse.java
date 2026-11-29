package com.pss.backend.database.dto;

import com.pss.backend.database.entity.Usuario;
import java.time.LocalDateTime;

public class UsuarioResponse {

    private Long id;
    private String nombres;
    private String apellidos;
    private String dui;
    private String telefono;
    private String email;
    private String departamento;
    private String rol;
    private String imagenDuiUri;
    private boolean sincronizado;
    private Long ultimoIntentoSync;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UsuarioResponse() {
    }

    public static UsuarioResponse fromEntity(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.setId(usuario.getId());
        response.setNombres(usuario.getNombres());
        response.setApellidos(usuario.getApellidos());
        response.setDui(usuario.getDui());
        response.setTelefono(usuario.getTelefono());
        response.setEmail(usuario.getEmail());
        response.setDepartamento(usuario.getDepartamento());
        response.setRol(usuario.getRol());
        response.setImagenDuiUri(usuario.getImagenDuiUri());
        response.setSincronizado(usuario.isSincronizado());
        response.setUltimoIntentoSync(usuario.getUltimoIntentoSync());
        response.setCreatedAt(usuario.getCreatedAt());
        response.setUpdatedAt(usuario.getUpdatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDui() {
        return dui;
    }

    public void setDui(String dui) {
        this.dui = dui;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getImagenDuiUri() {
        return imagenDuiUri;
    }

    public void setImagenDuiUri(String imagenDuiUri) {
        this.imagenDuiUri = imagenDuiUri;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }

    public Long getUltimoIntentoSync() {
        return ultimoIntentoSync;
    }

    public void setUltimoIntentoSync(Long ultimoIntentoSync) {
        this.ultimoIntentoSync = ultimoIntentoSync;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}