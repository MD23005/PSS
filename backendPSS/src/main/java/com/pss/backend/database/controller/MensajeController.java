package com.pss.backend.database.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pss.backend.database.entity.Mensaje;
import com.pss.backend.database.service.MensajeService;

@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private final MensajeService service;

    public MensajeController(MensajeService service) {
        this.service = service;
    }

    // Enviar un mensaje
    @PostMapping("/enviar/{chatId}/{emisorId}")
    public ResponseEntity<Mensaje> enviarMensaje(
            @PathVariable Long chatId,
            @PathVariable Long emisorId,
            @RequestBody Map<String, String> body) {

        String contenido = body.get("contenido");

        Mensaje nuevoMensaje = service.enviarMensaje(
                chatId, emisorId, contenido);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoMensaje);
    }

    // Obtener historial de mensajes de un chat
    @GetMapping("/chat/{chatId}")
    public ResponseEntity<List<Mensaje>> obtenerMensajes(
            @PathVariable Long chatId) {

        List<Mensaje> mensajes = service.obtenerMensajes(chatId);

        return ResponseEntity.ok(mensajes);
    }
}