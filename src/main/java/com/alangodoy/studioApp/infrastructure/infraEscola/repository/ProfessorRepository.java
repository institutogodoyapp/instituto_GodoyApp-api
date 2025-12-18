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

        List<Professor> findByInstrumentosId(Long instrumentoId);
        // Verifica se existe professor ativo com CPF
        boolean existsByCpfAndAtivoTrue(String cpf);

        // Verifica se existe professor (ativo ou inativo) com CPF
        boolean existsByCpf(String cpf);

        // Verifica se existe professor ativo com nome
        boolean existsByNomeAndAtivoTrue(String nome);

        // Verifica se existe professor (ativo ou inativo) com nome
        boolean existsByNome(String nome);

        // Busca professores ativos com paginação
        @EntityGraph(attributePaths = {"instrumento"})
        Page<Professor> findByAtivoTrue(Pageable pageable);

        // Busca todos os professores (ativos e inativos) com paginação
        @EntityGraph(attributePaths = {"instrumento"})
        Page<Professor> findAll(Pageable pageable);



        // Busca professores ativos que ensinam um instrumento específico
        @Query("SELECT p FROM Professor p JOIN p.instrumentos i WHERE i.id = :instrumentoId AND p.ativo = true")
        List<Professor> findByInstrumentoIdAndAtivoTrue(@Param("instrumentoId") Long instrumentoId);

        // Busca professores (ativos e inativos) que ensinam um instrumento específico
        @Query("SELECT p FROM Professor p JOIN p.instrumentos i WHERE i.id = :instrumentoId")
        List<Professor> findByInstrumentoId(@Param("instrumentoId") Long instrumentoId);

        // Busca professores ativos que não têm instrumentos específicos (ensinam todos)
        @Query("SELECT p FROM Professor p WHERE p.instrumentos IS EMPTY AND p.ativo = true")
        List<Professor> findProfessoresGenericosAndAtivoTrue();

        // Busca professores (ativos e inativos) que não têm instrumentos específicos
        @Query("SELECT p FROM Professor p WHERE p.instrumentos IS EMPTY")
        List<Professor> findProfessoresGenericos();


        @Query("SELECT DISTINCT p FROM Professor p LEFT JOIN p.instrumentos i " +
                "WHERE (i.id = :instrumentoId OR p.instrumentos IS EMPTY) AND p.ativo = true")
        List<Professor> findProfessoresDisponiveisParaInstrumentoAndAtivoTrue(@Param("instrumentoId") Long instrumentoId);


        @Query("SELECT DISTINCT p FROM Professor p LEFT JOIN p.instrumentos i " +
                "WHERE i.id = :instrumentoId OR p.instrumentos IS EMPTY")
        List<Professor> findProfessoresDisponiveisParaInstrumento(@Param("instrumentoId") Long instrumentoId);

        // Métodos adicionais para soft delete
        List<Professor> findAllByAtivoTrue();
        List<Professor> findAllByAtivoFalse();
        Optional<Professor> findByIdAndAtivoTrue(Long id);
        Optional<Professor> findByCpfAndAtivoTrue(String cpf);
        Optional<Professor> findByCpf(String cpf);
        long countByAtivoTrue();

        @Query("SELECT DISTINCT p FROM Professor p LEFT JOIN p.aulas i " +
                "WHERE (i.alunoInstrumento.aluno.id = :id OR p.aulas IS EMPTY) AND p.ativo = true")
    Optional<Professor> findByAlunoId(Long id);
}
