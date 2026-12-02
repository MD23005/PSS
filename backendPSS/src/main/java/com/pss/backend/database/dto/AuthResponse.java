package com.pss.backend.database.dto;

public class AuthResponse {

    private boolean requiresOtp;
    private String token;
    private String message;
    private Long cloudUserId;
    private String rol;

    public AuthResponse() {
    }

    public AuthResponse(boolean requiresOtp, String token, String message,
                        Long cloudUserId, String rol) {
        this.requiresOtp = requiresOtp;
        this.token = token;
        this.message = message;
        this.cloudUserId = cloudUserId;
        this.rol = rol;
    }

    public boolean isRequiresOtp() {
        return requiresOtp;
    }

    public void setRequiresOtp(boolean requiresOtp) {
        this.requiresOtp = requiresOtp;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getCloudUserId() {
        return cloudUserId;
    }

    public void setCloudUserId(Long cloudUserId) {
        this.cloudUserId = cloudUserId;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}