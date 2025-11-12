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

    List<Pedido> findByClienteId(Long clienteId);
  //  List<Pedido> findByStatus(StatusPedido status);


    // Método para contar pedidos com status diferente do especificado
    long countByStatusNot(StatusPedido status);
  Integer countByClienteId(Long clienteId);
    List<Pedido> findByClienteIdAndStatus(Long clienteId, StatusPedido status);

  @Query("SELECT p FROM Pedido p WHERE p.id = :id AND p.status = ENTREGUE" )
  Optional<Pedido> findByIdIncludingDeleted(@Param("id") Long id);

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
  @Query("SELECT p FROM Pedido p LEFT JOIN FETCH p.itens i LEFT JOIN FETCH i.servico WHERE p.id = :id")
  Optional<Pedido> findByIdWithItensAndServico(@Param("id") Long id);

  @Query("""
        SELECT new com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ReceitaServicoDTO(
            CAST(COUNT(p) AS Double),
            CAST(COUNT(p) AS Double),
            CAST(COALESCE(SUM(p.valorTotal), 0) AS Double)
        )
        FROM Pedido p
        WHERE p.dataPedido BETWEEN :dataInicio AND :dataFim
    """)
  ReceitaServicoDTO findReceitaServico(@Param("dataInicio") LocalDateTime dataInicio,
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
