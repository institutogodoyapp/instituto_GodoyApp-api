package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface AlunoInstrumentoRepository extends JpaRepository<AlunoInstrumento, Long> {

  boolean existsByAlunoIdAndInstrumentoId(Long alunoId, Long instrumentoId);

  @Query("SELECT COALESCE(COUNT(m.id) + 1, 1L) FROM AlunoInstrumento m WHERE m.ativo = true AND m.dataMatricula < :dataMatricula")
  Long proximoNumeroPorData(@Param("dataMatricula") LocalDateTime dataMatricula);
}
