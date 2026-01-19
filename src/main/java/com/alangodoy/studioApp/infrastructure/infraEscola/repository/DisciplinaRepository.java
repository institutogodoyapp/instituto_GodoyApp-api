package com.alangodoy.studioApp.infrastructure.infraEscola.repository;


import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Disciplina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    @Query("SELECT d FROM Disciplina d JOIN d.topicos t WHERE t.id = :topicoId")
    Optional<Disciplina> findByTopicoId(@Param("topicoId") Long topicoId);
}
