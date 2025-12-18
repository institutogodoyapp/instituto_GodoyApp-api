package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressoAlunoRepository extends JpaRepository<ProgressoAluno, Long> {

    @Query("SELECT pa FROM ProgressoAluno pa LEFT JOIN FETCH pa.disciplinas d WHERE pa.aluno.id = :alunoId And d.ativo = true")
    List<ProgressoAluno> findByAlunoIdWithDetails(Long alunoId);

    @Query("SELECT pa FROM ProgressoAluno pa LEFT JOIN FETCH pa.disciplinas WHERE pa.id = :id")
    Optional<ProgressoAluno> findByIdWithDetails(Long id);

    @Query("SELECT pa FROM ProgressoAluno pa LEFT JOIN FETCH pa.disciplinas pd LEFT JOIN FETCH pd.topicos WHERE pa.id = :id")
    Optional<ProgressoAluno> findByIdWithFullDetails(Long id);


    Optional<ProgressoAluno> findByAlunoId(Long alunoId);

    List<ProgressoAluno> findByInstrumentoId(Long instrumentoId);

    boolean existsByAlunoIdAndInstrumentoId(Long alunoId, Long instrumentoId);

    @Query("SELECT pa FROM ProgressoAluno pa LEFT JOIN FETCH pa.disciplinas WHERE pa.id = :progressoAlunoId")
    Optional<ProgressoAluno> findByIdWithDisciplinas(Long progressoAlunoId);

    void deleteByAlunoId(Long id);

    boolean existsProgressoAlunoByAlunoInstrumentoId(Long id);
}

