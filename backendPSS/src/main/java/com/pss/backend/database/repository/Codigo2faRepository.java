package com.pss.backend.database.repository;

import com.pss.backend.database.entity.Codigo2FA;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Codigo2faRepository extends JpaRepository<Codigo2FA, Long> {

    Optional<Codigo2FA> findTopByEmailAndUsadoFalseOrderByIdDesc(String email);

    List<Codigo2FA> findAllByEmailAndUsadoFalse(String email);
}