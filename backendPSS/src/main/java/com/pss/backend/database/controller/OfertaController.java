package com.pss.backend.database.controller;

import com.pss.backend.database.entity.Oferta;
import com.pss.backend.database.service.OfertaService;

import com.pss.backend.database.dto.CrearOfertaRequest;
import com.pss.backend.database.dto.OfertaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final OfertaService ofertaService;

    public OfertaController(OfertaService ofertaService) {
        this.ofertaService = ofertaService;
    }

    // Registrar una oferta
    @PostMapping
    public ResponseEntity<OfertaResponse> registrarOferta(
            @Valid @RequestBody CrearOfertaRequest request) {

        Oferta oferta = ofertaService.registrarOferta(
                request.subastaId(),
                request.compradorId(),
                request.monto()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirDTO(oferta));
    }

    // Listar todas las ofertas
    @GetMapping
    public ResponseEntity<List<OfertaResponse>> listarOfertas() {

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertas()
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Obtener una oferta por ID
    @GetMapping("/{id}")
    public ResponseEntity<OfertaResponse> obtenerOferta(
            @PathVariable Long id) {

        Oferta oferta = ofertaService.obtenerOferta(id);

        return ResponseEntity.ok(convertirDTO(oferta));
    }

    // Obtener historial de una subasta
    @GetMapping("/subasta/{subastaId}")
    public ResponseEntity<List<OfertaResponse>> listarPorSubasta(
            @PathVariable Long subastaId) {

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorSubasta(subastaId)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Obtener ofertas de un comprador
    @GetMapping("/comprador/{compradorId}")
    public ResponseEntity<List<OfertaResponse>> listarPorComprador(
            @PathVariable Long compradorId) {

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorComprador(compradorId)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Obtener oferta más alta de una subasta
    @GetMapping("/subasta/{subastaId}/mayor")
    public ResponseEntity<OfertaResponse> obtenerOfertaMasAlta(
            @PathVariable Long subastaId) {

        Optional<Oferta> oferta =
                ofertaService.obtenerOfertaMasAlta(subastaId);

        return oferta.map(value ->
                ResponseEntity.ok(convertirDTO(value))
        ).orElseGet(() -> ResponseEntity.noContent().build());
    }

    // Obtener última oferta de una subasta
    @GetMapping("/subasta/{subastaId}/ultima")
    public ResponseEntity<OfertaResponse> obtenerUltimaOferta(
            @PathVariable Long subastaId) {

        Optional<Oferta> oferta =
                ofertaService.obtenerUltimaOferta(subastaId);

        return oferta.map(value ->
                ResponseEntity.ok(convertirDTO(value))
        ).orElseGet(() -> ResponseEntity.noContent().build());
    }

    // Obtener ofertas de un comprador en una subasta
    @GetMapping("/subasta/{subastaId}/comprador/{compradorId}")
    public ResponseEntity<List<OfertaResponse>> listarPorCompradorYSubasta(
            @PathVariable Long subastaId,
            @PathVariable Long compradorId) {

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorCompradorYSubasta(
                        subastaId, compradorId)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Convertir entidad a DTO
    private OfertaResponse convertirDTO(Oferta oferta) {

        return new OfertaResponse(
                oferta.getId(),
                oferta.getSubasta().getId(),
                oferta.getComprador().getId(),
                oferta.getMonto(),
                oferta.getFechaHora()
        );
    }
}