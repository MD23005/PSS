package com.pss.backend.database.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pss.backend.database.entity.Chat;
import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.entity.Comprador;
import com.pss.backend.database.repository.ChatRepository;
import com.pss.backend.database.repository.VendedorRepository;
import com.pss.backend.database.repository.CompradorRepository;

import jakarta.transaction.Transactional;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final VendedorRepository vendedorRepository;
    private final CompradorRepository compradorRepository;

    public ChatService(
            ChatRepository chatRepository,
            VendedorRepository vendedorRepository,
            CompradorRepository compradorRepository) {

        this.chatRepository = chatRepository;
        this.vendedorRepository = vendedorRepository;
        this.compradorRepository = compradorRepository;
    }

    // Crear un chat entre comprador y vendedor
    @Transactional
    public Chat crearChat(Long vendedorId, Long compradorId) {

        if (vendedorId.equals(compradorId)) {
            throw new IllegalArgumentException(
                    "Un usuario no puede crear un chat consigo mismo");
        }

        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vendedor no encontrado"));

        Comprador comprador = compradorRepository.findById(compradorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Comprador no encontrado"));

        Chat chat = new Chat();
        chat.setVendedor(vendedor);
        chat.setComprador(comprador);
        chat.setActive(true);

        return chatRepository.save(chat);
    }

    // Obtener todos los chats activos de un vendedor
    @Transactional
    public List<Chat> obtenerChatsVendedor(Long vendedorId) {

        if (!vendedorRepository.existsById(vendedorId)) {
            throw new IllegalArgumentException("Vendedor no encontrado");
        }

        return chatRepository.findChatsByVendedorId(vendedorId);
    }

    // Obtener un chat por su ID
    @Transactional
    public Chat obtenerChat(Long chatId) {

        return chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Chat no encontrado"));
    }

    // Desactivar un chat (borrado lógico)
    @Transactional
    public void eliminarChat(Long chatId) {

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Chat no encontrado"));

        chat.setActive(false);

        chatRepository.save(chat);
    }
}
