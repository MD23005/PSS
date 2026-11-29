package com.pss.backend.database.controller;

import com.pss.backend.database.service.TwoFactorService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/2fa")
public class TwoFactorController {

    private final TwoFactorService twoFactorService;

    public TwoFactorController(TwoFactorService twoFactorService) {
        this.twoFactorService = twoFactorService;
    }

    @PostMapping("/enviar")
    public ResponseEntity<Map<String, Object>> enviar(@RequestBody Map<String, String> body) {
        String email = body != null ? body.get("email") : null;
        twoFactorService.enviarCodigo(email);
        return ResponseEntity.ok(Map.of(
                "enviado", true,
                "mensaje", "Código de 4 dígitos enviado al correo"
        ));
    }

    @PostMapping("/verificar")
    public ResponseEntity<Map<String, Object>> verificar(@RequestBody Map<String, String> body) {
        String email = body != null ? body.get("email") : null;
        String codigo = body != null ? body.get("codigo") : null;
        boolean valido = twoFactorService.verificarCodigo(email, codigo);
        return ResponseEntity.ok(Map.of(
                "verificado", valido,
                "mensaje", "Código 2FA validado correctamente"
        ));
    }
}
