

package com.pss.backend.database.controller;

import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.security.JwtService;
import com.pss.backend.database.service.CompradorService;
import com.pss.backend.database.service.TwoFactorService;
import com.pss.backend.database.service.VendedorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final VendedorService vendedorService;
    private final CompradorService compradorService;
    private final TwoFactorService twoFactorService;
    private final JwtService jwtService;

    public AuthController(
            VendedorService vendedorService,
            CompradorService compradorService,
            TwoFactorService twoFactorService,
            JwtService jwtService) {

        this.vendedorService = vendedorService;
        this.compradorService = compradorService;
        this.twoFactorService = twoFactorService;
        this.jwtService = jwtService;
    }

    // LOGIN DEL VENDEDOR: requiere verificación OTP.
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginVendedor(
            @RequestBody Map<String, String> credenciales) {

        if (credenciales == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar las credenciales");
        }

        String email = credenciales.get("email");
        String password = credenciales.get("password");

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo y la contraseña son obligatorios");
        }

        Vendedor vendedor = vendedorService.login(email, password);

        twoFactorService.enviarCodigo(vendedor.getEmail());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requiresOtp", true);
        data.put("token", null);
        data.put("message", "Código de verificación enviado al correo");
        data.put("cloudUserId", vendedor.getId());
        data.put("rol", "VENDEDOR");

        return crearRespuesta(
                "Credenciales correctas. Verifique su correo",
                data);
    }

    // VERIFICAR OTP DEL VENDEDOR Y GENERAR JWT.
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verificarOtp(
            @RequestBody Map<String, String> solicitud) {

        if (solicitud == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar los datos de verificación");
        }

        String email = solicitud.get("email");
        String otpCode = solicitud.get("otpCode");

        if (email == null || email.isBlank() ||
                otpCode == null || otpCode.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo y el código OTP son obligatorios");
        }

        boolean verificado =
                twoFactorService.verificarCodigo(email, otpCode);

        if (!verificado) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "El código de verificación es incorrecto o ha expirado");
        }

        Vendedor vendedor = vendedorService.buscarPorEmail(email);

        String token = jwtService.generarToken(
                vendedor.getEmail(),
                vendedor.getId(),
                "VENDEDOR"
        );

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requiresOtp", false);
        data.put("token", token);
        data.put("message", "Autenticación completada correctamente");
        data.put("cloudUserId", vendedor.getId());
        data.put("rol", "VENDEDOR");

        return crearRespuesta(
                "Autenticación completada correctamente",
                data);
    }

    // LOGIN DEL COMPRADOR: genera JWT después de validar contraseña.
    @PostMapping("/comprador-login")
    public ResponseEntity<Map<String, Object>> loginComprador(
            @RequestBody Map<String, String> credenciales) {

        if (credenciales == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar las credenciales");
        }

        String email = credenciales.get("email");
        String password = credenciales.get("password");

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo y la contraseña son obligatorios");
        }

        Comprador comprador =
                compradorService.login(email, password);

        String token = jwtService.generarToken(
                comprador.getEmail(),
                comprador.getId(),
                "COMPRADOR"
        );

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("requiresOtp", false);
        data.put("token", token);
        data.put("message", "Inicio de sesión completado correctamente");
        data.put("cloudUserId", comprador.getId());
        data.put("rol", "COMPRADOR");

        return crearRespuesta(
                "Inicio de sesión completado correctamente",
                data);
    }

    // Construir respuesta compatible con ApiResponse<AuthResponse>.
    private ResponseEntity<Map<String, Object>> crearRespuesta(
            String mensaje,
            Map<String, Object> data) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", mensaje);
        response.put("data", data);

        return ResponseEntity.ok(response);
    }
}