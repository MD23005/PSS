package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByDui(String dui);

    boolean existsByEmail(String email);

    boolean existsByDui(String dui);

    boolean existsByAliasPublico(String aliasPublico);

    Optional<Usuario> findByAliasPublico(String aliasPublico);

    List<Usuario> findAllByOrderByIdDesc();
}