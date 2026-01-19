package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository;


import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.MetricasServicosDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ReceitaServicoDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Pedido;
import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {


    Integer countByClienteId(Long clienteId);

    List<Pedido> findByClienteIdAndStatus(Long clienteId, StatusPedido status);

    @Query("SELECT p FROM Pedido p JOIN FETCH p.cliente AND WHERE p.ativo = true ")
    List<Pedido> findAllWithClienteAndAtivoTrue();

    @Query("""
                SELECT new com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.MetricasServicosDTO(
                    CAST(COUNT(p) AS Integer),
                    CAST(COUNT(p) AS Integer),
                    CAST(COALESCE(SUM(p.valorTotal), 0) AS Double)
                )
                FROM Pedido p
                WHERE p.dataPedido BETWEEN :dataInicio AND :dataFim
            """)
    MetricasServicosDTO findMetricasServico(@Param("dataInicio") LocalDateTime dataInicio,
                                            @Param("dataFim") LocalDateTime dataFim);


    // Método original com LocalDateTime
    List<Pedido> findByDataPedidoBetween(LocalDateTime inicio, LocalDateTime fim);

    // Sobrecarga com LocalDate (método default)
    default List<Pedido> findByDataPedidoBetween(LocalDate inicio, LocalDate fim) {
        return findByDataPedidoBetween(
                inicio.atStartOfDay(),
                fim.atTime(23, 59, 59)
        );
    }

    @Query("SELECT SUM(p.valorTotal) FROM Pedido p " +
            "WHERE p.status = :status " +
            "AND p.dataEntrega BETWEEN :inicio AND :fim")
    BigDecimal sumValorTotalByStatusAndPeriodo(@Param("status") StatusPedido status,
                                               @Param("inicio") LocalDate inicio,
                                               @Param("fim") LocalDate fim);

    Integer countByStatusAndDataPedidoBetween(StatusPedido status, LocalDateTime inicio, LocalDateTime fim);


}
