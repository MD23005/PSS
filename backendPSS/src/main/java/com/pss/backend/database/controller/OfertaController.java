
 package com.pss.backend.database.controller;

import com.pss.backend.database.dto.CrearOfertaRequest;
import com.pss.backend.database.dto.OfertaResponse;
import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.entity.Oferta;
import com.pss.backend.database.repository.CompradorRepository;
import com.pss.backend.database.service.OfertaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final OfertaService ofertaService;
    private final CompradorRepository compradorRepository;

    public OfertaController(
            OfertaService ofertaService,
            CompradorRepository compradorRepository) {

        this.ofertaService = ofertaService;
        this.compradorRepository = compradorRepository;
    }

    @PostMapping
    public ResponseEntity<OfertaResponse> registrarOferta(
            @Valid @RequestBody CrearOfertaRequest request,
            Authentication authentication) {

        Comprador comprador = obtenerCompradorAutenticado(authentication);

        Oferta oferta = ofertaService.registrarOferta(
                request.subastaId(),
                comprador.getId(),
                request.monto()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirDTO(oferta));
    }

    @GetMapping("/mis-ofertas")
    public ResponseEntity<List<OfertaResponse>> listarMisOfertas(
            Authentication authentication) {

        Comprador comprador = obtenerCompradorAutenticado(authentication);

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorComprador(comprador.getId())
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    @GetMapping("/subasta/{subastaId}/mis-ofertas")
    public ResponseEntity<List<OfertaResponse>> listarMisOfertasPorSubasta(
            @PathVariable Long subastaId,
            Authentication authentication) {

        Comprador comprador = obtenerCompradorAutenticado(authentication);

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorCompradorYSubasta(
                        subastaId,
                        comprador.getId()
                ).stream()
                 .map(this::convertirDTO)
                 .toList();

        return ResponseEntity.ok(ofertas);
    }

    @GetMapping
    public ResponseEntity<List<OfertaResponse>> listarOfertas() {

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertas()
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfertaResponse> obtenerOferta(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                convertirDTO(ofertaService.obtenerOferta(id))
        );
    }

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

    @GetMapping("/comprador/{compradorId}")
    public ResponseEntity<List<OfertaResponse>> listarPorComprador(
            @PathVariable Long compradorId,
            Authentication authentication) {

        Comprador comprador = obtenerCompradorAutenticado(authentication);

        if (!comprador.getId().equals(compradorId)) {
            throw new AccessDeniedException(
                    "No puedes consultar las ofertas de otro comprador");
        }

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorComprador(comprador.getId())
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(ofertas);
    }

    @GetMapping("/subasta/{subastaId}/mayor")
    public ResponseEntity<OfertaResponse> obtenerOfertaMasAlta(
            @PathVariable Long subastaId) {

        Optional<Oferta> oferta =
                ofertaService.obtenerOfertaMasAlta(subastaId);

        return oferta.map(value ->
                ResponseEntity.ok(convertirDTO(value))
        ).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/subasta/{subastaId}/ultima")
    public ResponseEntity<OfertaResponse> obtenerUltimaOferta(
            @PathVariable Long subastaId) {

        Optional<Oferta> oferta =
                ofertaService.obtenerUltimaOferta(subastaId);

        return oferta.map(value ->
                ResponseEntity.ok(convertirDTO(value))
        ).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/subasta/{subastaId}/comprador/{compradorId}")
    public ResponseEntity<List<OfertaResponse>> listarPorCompradorYSubasta(
            @PathVariable Long subastaId,
            @PathVariable Long compradorId,
            Authentication authentication) {

        Comprador comprador = obtenerCompradorAutenticado(authentication);

        if (!comprador.getId().equals(compradorId)) {
            throw new AccessDeniedException(
                    "No puedes consultar las ofertas de otro comprador");
        }

        List<OfertaResponse> ofertas =
                ofertaService.listarOfertasPorCompradorYSubasta(
                        subastaId,
                        comprador.getId()
                ).stream()
                 .map(this::convertirDTO)
                 .toList();

        return ResponseEntity.ok(ofertas);
    }

    private Comprador obtenerCompradorAutenticado(
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException(
                    "Debes iniciar sesión para realizar esta operación");
        }

        boolean esComprador = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_COMPRADOR"));

        if (!esComprador) {
            throw new AccessDeniedException(
                    "Esta operación está disponible solamente para compradores");
        }

        return compradorRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "No se encontró el comprador de la sesión"));
    }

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