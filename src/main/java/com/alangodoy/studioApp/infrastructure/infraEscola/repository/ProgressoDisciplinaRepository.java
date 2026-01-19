package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoDisciplina;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressoDisciplinaRepository extends JpaRepository<ProgressoDisciplina, Long> {

   @Query("SELECT pd FROM ProgressoDisciplina pd LEFT JOIN FETCH pd.topicos WHERE pd.id = :id")
   Optional<ProgressoDisciplina> findByIdWithTopicos(Long id);

   List<ProgressoDisciplina> findByDisciplinaId(Long disciplinaId);
}