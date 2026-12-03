

package com.pss.backend.database.controller;

import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.service.CompradorService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/compradores")
public class CompradorController {

    private final CompradorService compradorService;

    public CompradorController(CompradorService compradorService) {
        this.compradorService = compradorService;
    }

    // Registrar comprador
    @PostMapping
    public ResponseEntity<Comprador> registrarComprador(
            @RequestBody Comprador comprador) {

        Comprador nuevoComprador =
                compradorService.registrarComprador(comprador);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nuevoComprador);
    }

    // Sincronizar comprador
    @PostMapping("/sync")
    public ResponseEntity<Comprador> sincronizarComprador(
            @RequestBody Comprador comprador) {

        Comprador guardado =
                compradorService.sincronizarComprador(comprador);

        return ResponseEntity.ok(guardado);
    }

    // Iniciar sesión
    @PostMapping("/login")
    public ResponseEntity<Comprador> login(
            @RequestBody Map<String, String> credenciales) {

        String email = credenciales != null
                ? credenciales.get("email") : null;

        String password = credenciales != null
                ? credenciales.get("password") : null;

        Comprador comprador =
                compradorService.login(email, password);

        return ResponseEntity.ok(comprador);
    }

    // Obtener todos los compradores
    @GetMapping
    public ResponseEntity<List<Comprador>> obtenerTodos() {
        return ResponseEntity.ok(
                compradorService.obtenerTodos());
    }

    // Buscar comprador por ID
    @GetMapping("/{id}")
    public ResponseEntity<Comprador> obtenerPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                compradorService.obtenerPorId(id));
    }

    // Actualizar comprador
    @PutMapping("/{id}")
    public ResponseEntity<Comprador> actualizarComprador(
            @PathVariable Long id,
            @RequestBody Comprador datosActualizados) {

        return ResponseEntity.ok(
                compradorService.actualizarComprador(
                        id, datosActualizados));
    }
}
