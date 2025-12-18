package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoInstrumentoRepository extends JpaRepository<AlunoInstrumento, Long> {

  boolean  existsByAlunoIdAndInstrumentoId(Long alunoId, Long instrumentoId);
}
