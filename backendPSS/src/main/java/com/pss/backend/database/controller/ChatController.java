package com.pss.backend.database.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pss.backend.database.entity.Chat;
import com.pss.backend.database.service.ChatService;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    // Crear un chat
    @PostMapping("/crear")
    public ResponseEntity<Chat> crearChat(
            @RequestParam Long vendedorId,
            @RequestParam Long compradorId) {

        Chat nuevoChat = service.crearChat(vendedorId, compradorId);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoChat);
    }

    // Obtener todos los chats de un usuario
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Chat>> obtenerChatsVendedor(
            @PathVariable Long usuarioId) {

        List<Chat> chats = service.obtenerChatsVendedor(usuarioId);

        return ResponseEntity.ok(chats);
    }

    // Obtener un chat específico
    @GetMapping("/{chatId}")
    public ResponseEntity<Chat> obtenerChat(
            @PathVariable Long chatId) {

        Chat chat = service.obtenerChat(chatId);

        return ResponseEntity.ok(chat);
    }

    // Desactivar un chat
    @DeleteMapping("/eliminar/{chatId}")
    public ResponseEntity<Void> eliminarChat(
            @PathVariable Long chatId) {

        service.eliminarChat(chatId);

        return ResponseEntity.noContent().build();
    }
}