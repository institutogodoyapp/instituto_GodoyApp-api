package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.financeiro;

import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    // Método para buscar despesas por período
    List<Despesa> findByDataBetween(LocalDate inicio, LocalDate fim);

    // Método para somar diretamente no banco (opcional - mais eficiente)
    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByDataBetween(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);



    // Soma o valor total das despesas ATIVAS em um período
    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.ativo = true AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Soma o valor total das despesas (ativas e inativas) em um período
    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByPeriodoCompleto(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Busca despesas ativas por categoria
    List<Despesa> findByCategoriaIdAndAtivoTrue(Long categoriaId);

    // Busca despesas (ativas e inativas) por categoria
    List<Despesa> findByCategoriaId(Long categoriaId);

    // Busca despesas ativas por categoria e período
    @Query("SELECT d FROM Despesa d WHERE d.ativo = true AND d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    List<Despesa> findByCategoriaAndPeriodo(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Busca despesas (ativas e inativas) por categoria e período
    @Query("SELECT d FROM Despesa d WHERE d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    List<Despesa> findByCategoriaAndPeriodoCompleto(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Soma o valor por categoria em um período (apenas despesas ativas)
    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.ativo = true AND d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByCategoriaAndPeriodo(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Soma o valor por categoria em um período (ativas e inativas)
    @Query("SELECT SUM(d.valor) FROM Despesa d WHERE d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByCategoriaAndPeriodoCompleto(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}
