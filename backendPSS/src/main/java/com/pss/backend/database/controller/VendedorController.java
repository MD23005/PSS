package com.pss.backend.database.controller;

import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.service.VendedorService;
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
@RequestMapping("/api/vendedors")
public class VendedorController {

    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    // Registra o sincroniza un vendedor. El alias público se genera en el servidor
    // al crear la cuenta y se conserva en sincronizaciones posteriores.
    @PostMapping("/sync")
    public ResponseEntity<Vendedor> sincronizarVendedor(@RequestBody Vendedor vendedor) {
        Vendedor guardado = vendedorService.sincronizarVendedor(vendedor);
        return ResponseEntity.status(HttpStatus.OK).body(guardado);
    }

    @PostMapping("/login")
    public ResponseEntity<Vendedor> login(@RequestBody Map<String, String> credenciales) {
        String email = credenciales != null ? credenciales.get("email") : null;
        String password = credenciales != null ? credenciales.get("password") : null;
        Vendedor vendedor = vendedorService.login(email, password);
        return ResponseEntity.ok(vendedor);
    }

    @GetMapping
    public ResponseEntity<List<Vendedor>> listarTodos() {
        return ResponseEntity.ok(vendedorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vendedor> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.buscarPorId(id));
    }

    @GetMapping("/by-email")
    public ResponseEntity<Vendedor> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(vendedorService.buscarPorEmail(email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}