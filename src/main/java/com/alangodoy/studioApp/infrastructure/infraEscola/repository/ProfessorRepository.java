package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    // Verifica se existe professor ativo com CPF
    boolean existsByCpfAndAtivoTrue(String cpf);

    // Verifica se existe professor ativo com nome
    boolean existsByNomeAndAtivoTrue(String nome);

    // Verifica se existe professor (ativo ou inativo) com nome
    boolean existsByNome(String nome);

    // Busca todos os professores (ativos e inativos) com paginação
    @EntityGraph(attributePaths = {"instrumento"})
    Page<Professor> findAll(Pageable pageable);

    // Busca professores (ativos e inativos) que não têm instrumentos específicos
    @Query("SELECT p FROM Professor p WHERE p.instrumentos IS EMPTY")
    List<Professor> findProfessoresGenericos();


    @Query("SELECT DISTINCT p FROM Professor p LEFT JOIN p.instrumentos i " +
            "WHERE (i.id = :instrumentoId OR p.instrumentos IS EMPTY) AND p.ativo = true")
    List<Professor> findProfessoresDisponiveisParaInstrumentoAndAtivoTrue(@Param("instrumentoId") Long instrumentoId);


    Optional<Professor> findByIdAndAtivoTrue(Long id);


    @Query("SELECT DISTINCT p FROM Professor p LEFT JOIN p.aulas i " +
            "WHERE (i.alunoInstrumento.aluno.id = :id OR p.aulas IS EMPTY) AND p.ativo = true")
    Optional<Professor> findByAlunoId(Long id);
}
