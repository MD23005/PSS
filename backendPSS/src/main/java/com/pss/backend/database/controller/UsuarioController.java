package com.pss.backend.database.controller;

import com.pss.backend.database.dto.AuthResponse;
import com.pss.backend.database.entity.Usuario;
import com.pss.backend.database.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService vendedorService;

    public UsuarioController(UsuarioService vendedorService) {
        this.vendedorService = vendedorService;
    }

    // Registra o sincroniza un vendedor. El alias público se genera en el servidor
    // al crear la cuenta y se conserva en sincronizaciones posteriores.
    @PostMapping("/sync")
    public ResponseEntity<Usuario> sincronizarUsuario(@RequestBody Usuario vendedor) {
        Usuario guardado = vendedorService.sincronizarUsuario(vendedor);
        return ResponseEntity.status(HttpStatus.OK).body(guardado);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody Map<String, String> credenciales) {

        String email = credenciales != null ? credenciales.get("email") : null;
        String password = credenciales != null ? credenciales.get("password") : null;

        Usuario vendedor = vendedorService.login(email, password);

        AuthResponse response = new AuthResponse(
                false,
                null,
                "Credenciales correctas",
                vendedor.getId(),
                vendedor.getRol()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(vendedorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.buscarPorId(id));
    }

    @GetMapping("/by-email")
    public ResponseEntity<Usuario> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(vendedorService.buscarPorEmail(email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}