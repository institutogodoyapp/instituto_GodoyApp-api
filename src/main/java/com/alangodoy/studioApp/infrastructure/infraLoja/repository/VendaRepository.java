package com.alangodoy.studioApp.infrastructure.infraLoja.repository;


import com.alangodoy.studioApp.business.loja.dto.out.MetricasVendas;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByDataBetween(LocalDateTime inicio, LocalDateTime fim);


    // Consulta para contar vendas (método consultarQuantidadeVendasMensal)
    @Query("SELECT COUNT(v) FROM Venda v WHERE v.data BETWEEN :inicio AND :fim")
    long countByDataBetween(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);


    @Query("""
    SELECT new com.alangodoy.studioApp.business.loja.dto.out.MetricasVendas(
        CAST(COUNT(v) AS Integer),
        COALESCE(SUM(CAST(v.valorTotal AS double)), 0)
    )
    FROM Venda v
    WHERE v.data BETWEEN :dataInicio AND :dataFim
""")
    MetricasVendas findMetricasVendas(@Param("dataInicio") LocalDateTime dataInicio,
                                      @Param("dataFim") LocalDateTime dataFim);
}
