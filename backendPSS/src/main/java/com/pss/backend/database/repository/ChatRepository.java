package com.pss.backend.database.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pss.backend.database.entity.Chat;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {

    // Obtener los chats donde el usuario participa como vendedor
    List<Chat> findByVendedorIdAndIsActiveTrue(Long vendedorId);

    // Obtener los chats donde el usuario participa como comprador
    List<Chat> findByCompradorIdAndIsActiveTrue(Long compradorId);

    // Obtener los chats de un usuario, sin importar su rol
     List<Chat> findByVendedor_IdOrComprador_Id(Long vendedorId, Long compradorId);

    // Buscar un chat entre un vendedor y un comprador
    List<Chat> findByVendedor_IdAndComprador_IdAndIsActiveTrue(
            Long vendedorId, Long compradorId);
    
    @Query("""
        SELECT c FROM Chat c
        WHERE (c.vendedor.id = :userId OR c.comprador.id = :userId)
        AND c.isActive = true
    """)
    List<Chat> findChatsByUsuarioId(@Param("userId") Long userId);
}