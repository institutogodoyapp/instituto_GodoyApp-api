package com.alangodoy.studioApp.infrastructure.infraEscola.repository;


import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.enums.escola.InstrumentoTipo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstrumentoRepository extends JpaRepository<Instrumento, Long> {


   // Consultas básicas - apenas ativos
   boolean existsByNomeAndAtivoTrue(String nome);
   boolean existsByNomeIgnoreCaseAndAtivoTrue(String nome);

   // Consultas incluindo inativos (para casos específicos)
   boolean existsByNome(String nome);
   boolean existsByNomeIgnoreCase(String nome);

   // Consulta para alunos ativos
   @EntityGraph(attributePaths = {"alunos"})
   List<Instrumento> findByTipoAndAtivoTrue(InstrumentoTipo tipo);

   // Consulta incluindo inativos
   @EntityGraph(attributePaths = {"alunos"})
   List<Instrumento> findByTipo(InstrumentoTipo tipo);

   // Buscar apenas os instrumentos de um professor
   @Query("SELECT p.instrumentos FROM Professor p " +
           "JOIN p.instrumentos i " +
           "WHERE p.id = :professorId AND i.ativo = true")
   List<Instrumento> findInstrumentosByProfessorId(@Param("professorId") Long professorId);


   // Busca instrumento ativo com conteúdo completo
   @EntityGraph(attributePaths = {
           "conteudoProgramatico",
           "conteudoProgramatico.disciplinas",
           "conteudoProgramatico.disciplinas.topicos"
   })
   @Query("SELECT DISTINCT i FROM Instrumento i WHERE i.id = :id AND i.ativo = true")
   Optional<Instrumento> findWithConteudoCompletoByIdAndAtivoTrue(Long id);

   // Busca instrumento (qualquer status) com conteúdo completo
   @EntityGraph(attributePaths = {
           "conteudoProgramatico",
           "conteudoProgramatico.disciplinas",
           "conteudoProgramatico.disciplinas.topicos"
   })
   @Query("SELECT DISTINCT i FROM Instrumento i WHERE i.id = :id AND i.ativo = true")
   Optional<Instrumento> findWithConteudoCompletoById(Long id);

   // Busca instrumento ativo com conteúdo programático básico
   @EntityGraph(attributePaths = {"conteudoProgramatico"})
   Optional<Instrumento> findWithConteudoByIdAndAtivoTrue(Long id);

   // Busca instrumento (qualquer status) com conteúdo programático básico
   @EntityGraph(attributePaths = {"conteudoProgramatico"})
   Optional<Instrumento> findWithConteudoById(Long id);

   // Métodos adicionais para soft delete
   List<Instrumento> findAllByAtivoTrue();
   List<Instrumento> findAllByAtivoFalse();
   Optional<Instrumento> findByIdAndAtivoTrue(Long id);
   Optional<Instrumento> findByNomeAndAtivoTrue(String nome);
   Optional<Instrumento> findByNome(String nome);
   Optional<Instrumento> findByNomeIgnoreCase(String nome);



}