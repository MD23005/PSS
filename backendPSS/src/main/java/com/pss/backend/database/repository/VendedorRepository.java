package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    Optional<Vendedor> findByEmail(String email);

    Optional<Vendedor> findByDui(String dui);

    boolean existsByEmail(String email);

    boolean existsByDui(String dui);

    boolean existsByAliasPublico(String aliasPublico);

    Optional<Vendedor> findByAliasPublico(String aliasPublico);

    List<Vendedor> findAllByOrderByIdDesc();
}