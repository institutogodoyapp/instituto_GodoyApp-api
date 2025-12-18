package com.alangodoy.studioApp.infrastructure.infraEscola.repository;


import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlunoRepository extends JpaRepository <Aluno, Long> {

    // Busca por ID apenas se estiver ativo
    Optional<Aluno> findByIdAndAtivoTrue(Long id);

    // Busca por ID independente do status (para operações administrativas)
    @Override
    Optional<Aluno> findById(Long id);

    // Consulta otimizada para alunos ativos
    @EntityGraph(attributePaths = {"aulas", "mensalidades"})
    List<Aluno> findByAtivoTrue();

    // Consulta com paginação apenas para alunos ativos
    @EntityGraph(attributePaths = {"instrumento"})
    Page<Aluno> findByAtivoTrue(Pageable pageable);

    // Consulta com paginação incluindo inativos (apenas para admin)
    @EntityGraph(attributePaths = {"instrumento"})
    Page<Aluno> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"instrumento", "instrumento.disciplinas"})
    Optional<Aluno> findWithInstrumentoByIdAndAtivoTrue(Long id);

    // Para operações administrativas que precisam buscar inclusive inativos
    @EntityGraph(attributePaths = {"instrumento", "instrumento.disciplinas"})
    Optional<Aluno> findWithInstrumentoById(Long id);

    // Verifica se existe aluno ativo com o nome
    boolean existsByNomeAndAtivoTrue(String nome);

    // Verifica se existe aluno com o nome independente do status
    boolean existsByNome(String nome);

    boolean existsByCpf(String cpf);

    // Busca alunos ativos com aulas recorrentes
    List<Aluno> findByAulasRecorrenteTrueAndAtivoTrue();

    // Busca todos os alunos inativos
    List<Aluno> findByAtivoFalse();

    // Busca aluno ativo por nome
    Optional<Aluno> findByNomeAndAtivoTrue(String nome);

    // Busca aluno por nome independente do status
    Optional<Aluno> findByNome(String nome);

    // Contagem de alunos ativos
    long countByAtivoTrue();


}
