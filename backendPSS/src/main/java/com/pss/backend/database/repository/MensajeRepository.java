package com.pss.backend.database.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pss.backend.database.entity.Mensaje;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    // Obtener todos los mensajes de un chat
    List<Mensaje> findByChatIdOrderByFechaEnvioAsc(Long chatId);

    // Obtener los mensajes enviados por un usuario
    List<Mensaje> findByEmisorId(Long emisorId);

}
