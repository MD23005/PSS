package com.pss.backend.database.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.pss.backend.database.entity.Chat;
import com.pss.backend.database.entity.Mensaje;
import com.pss.backend.database.entity.Vendedor;
import com.pss.backend.database.repository.ChatRepository;
import com.pss.backend.database.repository.MensajeRepository;
import com.pss.backend.database.repository.VendedorRepository;

import jakarta.transaction.Transactional;

@Service
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final ChatRepository chatRepository;
    private final VendedorRepository usuarioRepository;

    public MensajeService(
            MensajeRepository mensajeRepository,
            ChatRepository chatRepository,
            VendedorRepository usuarioRepository) {
        this.mensajeRepository = mensajeRepository;
        this.chatRepository = chatRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Enviar un mensaje
    @Transactional
    public Mensaje enviarMensaje(Long chatId, Long emisorId, String contenido) {

        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El mensaje no puede estar vacío");
        }

        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new IllegalArgumentException("Chat no encontrado"));

        if (!chat.isActive()) {
            throw new IllegalArgumentException("El chat no está activo");
        }

        Vendedor emisor = usuarioRepository.findById(emisorId)
                .orElseThrow(() -> new IllegalArgumentException("Vendedor no encontrado"));

        // Verificar que el emisor pertenezca al chat
        boolean perteneceAlChat =
                chat.getVendedor().getId().equals(emisorId) ||
                chat.getComprador().getId().equals(emisorId);

        if (!perteneceAlChat) {
            throw new IllegalArgumentException("El usuario no pertenece a este chat");
        }

        Mensaje mensaje = new Mensaje();
        mensaje.setContenido(contenido);
        mensaje.setFechaEnvio(LocalDateTime.now());
        mensaje.setChat(chat);
        mensaje.setEmisor(emisor);

        return mensajeRepository.save(mensaje);
    }

    // Obtener historial de mensajes de un chat
    @Transactional
    public List<Mensaje> obtenerMensajes(Long chatId) {

        if (!chatRepository.existsById(chatId)) {
            throw new IllegalArgumentException("Chat no encontrado");
        }

        return mensajeRepository.findByChatIdOrderByFechaEnvioAsc(chatId);
    }
}