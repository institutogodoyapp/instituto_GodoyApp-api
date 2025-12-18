package com.alangodoy.studioApp.infrastructure.infraEscola.repository;


import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aula;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusAula;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AulaRepository extends JpaRepository<Aula, Long> {

    @EntityGraph(attributePaths = {"aluno", "professor"})
    List<Aula> findByAlunoIdOrderByDataHoraAsc(Long alunoId);

    boolean existsByDiaSemanaAulaAndHorarioAula(DayOfWeek diaSemanaAula, LocalTime horarioAula);


    boolean existsByProfessorIdAndDataHora(Long professorId, LocalDateTime dataHora);

    @EntityGraph(attributePaths = {"aluno"})
    List<Aula> findByAlunoIdAndStatus(Long alunoId, StatusAula status);


    @Query("SELECT a FROM Aula a WHERE FUNCTION('DAYOFWEEK', a.dataHora) = :diaSemana")
    List<Aula> findByDiaDaSemana(@Param("diaSemana") int diaSemana);

    @EntityGraph(attributePaths = {"aluno", "professor"})
    Page<Aula> findAll(Specification<Aula> spec, Pageable pageable);


    List<Aula> findByAndAlunoAtivoTrue();


    // Busca por aluno
    List<Aula> findByAlunoId(Long alunoId);

    List<Aula> findByProfessorId(Long professorId);

    // Busca por período
    List<Aula> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    // Busca por aluno e período


    List<Aula> findByAlunoIdAndDataHoraBetween( Long alunoId, LocalDateTime inicio, LocalDateTime fim);

    // Busca por dia da semana
    @Query("SELECT a FROM Aula a WHERE FUNCTION('DAYOFWEEK', a.dataHora) = :diaSemanaValue")
    List<Aula> findByDiaSemana(@Param("diaSemanaValue") int diaSemanaValue);

    // Busca por status
    List<Aula> findByStatus(StatusAula status);

    // Busca completa com Specification
    List<Aula> findAll(Specification<Aula> spec);

    boolean existsByAlunoInstrumentoAndDataHoraAfter(AlunoInstrumento alunoInstrumento, LocalDateTime dataHora);
    boolean existsByAlunoId(Long alunoId);

    boolean existsByProfessorAndDiaSemanaAulaAndHorarioAula(Professor professor, DayOfWeek diaSemana, LocalTime horario);

    List<Aula> findByAlunoAndDataHoraAfter(Aluno aluno, LocalDateTime localDateTime);

    List<Aula> findByAlunoAndRecorrenteTrue(Aluno aluno);


    List<Aula> findByProfessorIdAndDataHoraBetween(Long professorId, LocalDateTime localDateTime, LocalDateTime localDateTime1);

    boolean existsByAlunoAndProfessorAndDataHora(Aluno aluno, Professor professor, LocalDateTime dataHoraAula);

    Optional<Aula> findTopByAlunoOrderByDataHoraDesc(Aluno aluno);

    List<Aula> findByAlunoInstrumentoAndDataHoraAfter(AlunoInstrumento matricula, LocalDateTime now);
    @Modifying
    @Transactional
    @Query("""
           DELETE FROM Aula a
           WHERE a.alunoInstrumento = :matricula
             AND a.dataHora > :dataHora
           """)
    void deleteFutureAulasByAlunoInstrumento(
            @Param("matricula") AlunoInstrumento matricula,
            @Param("dataHora") LocalDateTime dataHora
    );
}



