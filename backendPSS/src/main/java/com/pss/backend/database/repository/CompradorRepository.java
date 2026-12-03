package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Comprador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompradorRepository extends JpaRepository<Comprador, Long> {

    Optional<Comprador> findByEmail(String email);

    Optional<Comprador> findByDui(String dui);

    Optional<Comprador> findByAliasPublico(String aliasPublico);
}
