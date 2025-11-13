package com.alangodoy.studioApp.infrastructure.infraLoja.repository;


import com.alangodoy.studioApp.business.loja.dto.out.MetricaDeEstoqueDTO;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    // Busca apenas produtos ativos
    List<Produto> findByAtivoTrue();

    // Busca por ID apenas se estiver ativo
    Optional<Produto> findByIdAndAtivoTrue(Long id);

    @Query("SELECT p FROM Produto p WHERE p.id = :id")
    Optional<Produto> findByIdIncludingDeleted(@Param("id") Long id);

    // Método padrão que ignora deletados
    Optional<Produto> findById(Long id);
   boolean existsByNome(String nome);

    @Query("""
    SELECT new com.alangodoy.studioApp.business.loja.dto.out.MetricaDeEstoqueDTO(
        CAST(COUNT(CASE WHEN p.quantidadeEstoque < p.estoqueMinimo AND p.quantidadeEstoque > 0 THEN 1 END) AS Integer),
        CAST(COUNT(p) AS Integer),
        CAST(COUNT(CASE WHEN p.quantidadeEstoque = 0 THEN 1 END) AS Integer),
        COALESCE(SUM(p.quantidadeEstoque * CAST(p.precoVenda AS double)), 0)
    )
    FROM Produto p 
    WHERE p.ativo = true
""")
    MetricaDeEstoqueDTO findMetricasEstoque();


    @Query("SELECT p FROM Produto p WHERE p.ativo = true AND p.quantidadeEstoque > 0")
    List<Produto> findByAtivoTrueAndWithEstoque();
}

