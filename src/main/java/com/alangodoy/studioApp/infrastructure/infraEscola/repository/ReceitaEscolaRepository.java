package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.ReceitaEscola;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceitaEscolaRepository extends JpaRepository<ReceitaEscola, Long> {
}
