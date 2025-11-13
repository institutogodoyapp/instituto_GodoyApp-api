package com.alangodoy.studioApp.infrastructure.infraEscola.repository;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.DespesasEscola;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DespesasEscolaRepository extends JpaRepository<DespesasEscola, Long> {


    // Busca despesas ativas por período
    List<DespesasEscola> findByDataBetweenAndAtivoTrue(LocalDate inicio, LocalDate fim);

    // Busca despesas (ativas e inativas) por período
    List<DespesasEscola> findByDataBetween(LocalDate inicio, LocalDate fim);

    // Soma o valor total das despesas ATIVAS em um período
    @Query("SELECT SUM(d.valor) FROM DespesasEscola d WHERE d.ativo = true AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Soma o valor total das despesas (ativas e inativas) em um período
    @Query("SELECT SUM(d.valor) FROM DespesasEscola d WHERE d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByPeriodoCompleto(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Busca despesas ativas por categoria
    List<DespesasEscola> findByCategoriaIdAndAtivoTrue(Long categoriaId);

    // Busca despesas (ativas e inativas) por categoria
    List<DespesasEscola> findByCategoriaId(Long categoriaId);

    // Busca despesas ativas por categoria e período
    @Query("SELECT d FROM DespesasEscola d WHERE d.ativo = true AND d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    List<DespesasEscola> findByCategoriaAndPeriodo(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Busca despesas (ativas e inativas) por categoria e período
    @Query("SELECT d FROM DespesasEscola d WHERE d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    List<DespesasEscola> findByCategoriaAndPeriodoCompleto(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Soma o valor por categoria em um período (apenas despesas ativas)
    @Query("SELECT SUM(d.valor) FROM DespesasEscola d WHERE d.ativo = true AND d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByCategoriaAndPeriodo(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Soma o valor por categoria em um período (ativas e inativas)
    @Query("SELECT SUM(d.valor) FROM DespesasEscola d WHERE d.categoria.id = :categoriaId AND d.data BETWEEN :inicio AND :fim")
    BigDecimal sumValorByCategoriaAndPeriodoCompleto(
            @Param("categoriaId") Long categoriaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    // Métodos adicionais para soft delete
    List<DespesasEscola> findAllByAtivoTrue();

    List<DespesasEscola> findAllByAtivoFalse();

    Optional<DespesasEscola> findByIdAndAtivoTrue(Long id);

    long countByAtivoTrue();
}
