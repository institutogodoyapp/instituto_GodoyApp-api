package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {
    // Query JPQL para buscar tópicos por disciplina
    @Query("SELECT t FROM Topico t WHERE t.disciplina.id = :disciplinaId")
    List<Topico> findByDisciplinaId(Long disciplinaId);

}
