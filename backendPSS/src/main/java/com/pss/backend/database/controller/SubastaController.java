package com.pss.backend.database.controller;

import com.pss.backend.database.entity.Subasta;
import com.pss.backend.database.entity.EstadoSubasta;
import com.pss.backend.database.service.SubastaService;

import com.pss.backend.database.dto.CrearSubastaRequest;
import com.pss.backend.database.dto.SubastaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subastas")
public class SubastaController {

    private final SubastaService subastaService;

    public SubastaController(SubastaService subastaService) {
        this.subastaService = subastaService;
    }

    // Crear una subasta
    @PostMapping
    public ResponseEntity<SubastaResponse> crearSubasta(
            @Valid @RequestBody CrearSubastaRequest request) {

        Subasta subasta = subastaService.crearSubasta(
                request.vendedorId(),
                request.productoId(),
                request.precioInicial(),
                request.fechaHoraInicio(),
                request.fechaHoraFinalizacion()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirDTO(subasta));
    }

    // Listar todas las subastas
    @GetMapping
    public ResponseEntity<List<SubastaResponse>> listarSubastas() {

        List<SubastaResponse> subastas =
                subastaService.listarSubastas()
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(subastas);
    }

    // Obtener una subasta por ID
    @GetMapping("/{id}")
    public ResponseEntity<SubastaResponse> obtenerSubasta(
            @PathVariable Long id) {

        Subasta subasta = subastaService.obtenerSubasta(id);

        return ResponseEntity.ok(convertirDTO(subasta));
    }

    // Obtener subastas de un vendedor
    @GetMapping("/vendedor/{vendedorId}")
    public ResponseEntity<List<SubastaResponse>> listarPorVendedor(
            @PathVariable Long vendedorId) {

        List<SubastaResponse> subastas =
                subastaService.listarPorVendedor(vendedorId)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(subastas);
    }

    // Obtener subastas por estado
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<SubastaResponse>> listarPorEstado(
            @PathVariable EstadoSubasta estado) {

        List<SubastaResponse> subastas =
                subastaService.listarPorEstado(estado)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(subastas);
    }

    // Obtener subastas de un vendedor por estado
    @GetMapping("/vendedor/{vendedorId}/estado/{estado}")
    public ResponseEntity<List<SubastaResponse>> listarPorVendedorYEstado(
            @PathVariable Long vendedorId,
            @PathVariable EstadoSubasta estado) {

        List<SubastaResponse> subastas =
                subastaService.listarPorVendedorYEstado(
                        vendedorId, estado)
                        .stream()
                        .map(this::convertirDTO)
                        .toList();

        return ResponseEntity.ok(subastas);
    }

    // Cancelar una subasta
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<SubastaResponse> cancelarSubasta(
            @PathVariable Long id) {

        Subasta subasta = subastaService.cancelarSubasta(id);

        return ResponseEntity.ok(convertirDTO(subasta));
    }

    // Convertir entidad a DTO
    private SubastaResponse convertirDTO(Subasta subasta) {

        return new SubastaResponse(
                subasta.getId(),
                subasta.getVendedor().getId(),
                subasta.getProducto().getId(),
                subasta.getPrecioInicial(),
                subasta.getPrecioActual(),
                subasta.getFechaHoraInicio(),
                subasta.getFechaHoraFinalizacion(),
                subasta.getEstado()
        );
    }
}