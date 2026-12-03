
package com.pss.backend.database.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;

    private static final long DURACION_TOKEN_HORAS = 8;

    public JwtService() {

        String secret = System.getenv("PSS_JWT_SECRET");

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "No se encontró la variable de entorno PSS_JWT_SECRET");
        }

        try {
            byte[] keyBytes = Decoders.BASE64.decode(secret);

            if (keyBytes.length < 32) {
                throw new IllegalStateException(
                        "La clave JWT debe tener al menos 256 bits");
            }

            this.secretKey = Keys.hmacShaKeyFor(keyBytes);

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "La variable PSS_JWT_SECRET no contiene una clave Base64 válida",
                    e);
        }
    }

    public String generarToken(String email, Long userId, String rol) {

        if (email == null || email.isBlank() ||
                userId == null ||
                rol == null || rol.isBlank()) {

            throw new IllegalArgumentException(
                    "El correo, ID y rol son obligatorios");
        }

        Instant ahora = Instant.now();

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("rol", rol.toUpperCase())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(
                        ahora.plus(DURACION_TOKEN_HORAS, ChronoUnit.HOURS)))
                .signWith(secretKey)
                .compact();
    }

    public Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerEmail(String token) {
        return obtenerClaims(token).getSubject();
    }

    public Long obtenerUserId(String token) {
        return obtenerClaims(token).get("userId", Long.class);
    }

    public String obtenerRol(String token) {
        return obtenerClaims(token).get("rol", String.class);
    }

    public boolean esTokenValido(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Claims claims = obtenerClaims(token);

            return claims.getSubject() != null &&
                    claims.getExpiration() != null &&
                    claims.getExpiration().after(new Date());

        } catch (Exception e) {
            return false;
        }
    }
}
