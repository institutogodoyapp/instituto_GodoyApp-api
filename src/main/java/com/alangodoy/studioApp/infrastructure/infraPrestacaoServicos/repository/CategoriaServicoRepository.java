package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository;


import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.CategoriaServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaServicoRepository extends JpaRepository<CategoriaServico, Long> {
    Optional<CategoriaServico> findByNome(String nome);
    List<CategoriaServico> findByAtivoTrue();
    boolean existsByNome(String nome);

    @Query("SELECT COUNT(s) FROM ServicoMusical s WHERE s.categoria.id = :categoriaId")
    Integer contarServicosPorCategoria(@Param("categoriaId") Long categoriaId);


    @Query("SELECT c, (COUNT(s) > 0) " +
            "FROM CategoriaServico c " +
            "LEFT JOIN ServicoMusical s ON s.categoria.id = c.id AND s.ativo = true " +
            "WHERE c.ativo = true " +
            "GROUP BY c")
    List<Object[]> findAllWithServicoFlag();
}