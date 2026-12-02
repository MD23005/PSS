package com.pss.backend.database.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pss.backend.database.entity.Chat;
import com.pss.backend.database.entity.Usuario;
import com.pss.backend.database.repository.ChatRepository;
import com.pss.backend.database.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UsuarioRepository usuarioRepository;

    public ChatService(
            ChatRepository chatRepository,
            UsuarioRepository usuarioRepository) {
        this.chatRepository = chatRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Crear un chat entre comprador y vendedor
    @Transactional
    public Chat crearChat(Long vendedorId, Long compradorId) {

        if (vendedorId.equals(compradorId)) {
            throw new IllegalArgumentException(
                    "Un usuario no puede crear un chat consigo mismo");
        }

        Usuario vendedor = usuarioRepository.findById(vendedorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Usuario comprador = usuarioRepository.findById(compradorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        Chat chat = new Chat();
        chat.setVendedor(vendedor);
        chat.setComprador(comprador);
        chat.setActive(true);

        return chatRepository.save(chat);
    }

    // Obtener todos los chats activos de un usuario
    @Transactional
    public List<Chat> obtenerChatsUsuario(Long usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        return chatRepository.findChatsByUsuarioId(usuarioId);
    }

    // Obtener un chat por su ID
    @Transactional
    public Chat obtenerChat(Long chatId) {

        return chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat no encontrado"));
    }

    // Desactivar un chat (borrado lógico)
    @Transactional
    public void eliminarChat(Long chatId) {

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat no encontrado"));

        chat.setActive(false);

        chatRepository.save(chat);
    }
}
