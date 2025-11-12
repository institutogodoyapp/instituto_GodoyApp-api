package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaDespesasEscolaRepository extends JpaRepository<CategoriaDespesasEscola, Long> {

    Optional<CategoriaDespesasEscola> findByNome(String nome);

    boolean existsByNomeAndAtivoTrue(String nome);
}
