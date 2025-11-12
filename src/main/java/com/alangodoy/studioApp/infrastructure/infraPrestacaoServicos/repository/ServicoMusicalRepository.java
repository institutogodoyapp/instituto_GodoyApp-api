package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository;

import com.alangodoy.studioApp.business.loja.dto.out.MetricasVendas;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.MetricasServicosDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ServicoMusical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ServicoMusicalRepository extends JpaRepository<ServicoMusical, Long> {

    List<ServicoMusical> findByNomeContaining(String nome);
 //   List<ServicoMusical> findByTipo(TipoServico tipo);





}
