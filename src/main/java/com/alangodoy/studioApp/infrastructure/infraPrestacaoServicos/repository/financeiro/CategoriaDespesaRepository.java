package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.financeiro;

import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.CategoriaDespesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoriaDespesaRepository extends JpaRepository<CategoriaDespesa, Long> {

    Optional<CategoriaDespesasEscola> findByNome(String nome);
    @Query("SELECT COUNT(d) > 0 FROM Despesa d WHERE d.categoria.id = :categoriaId")
    boolean existsDespesasByCategoriaId(@Param("categoriaId") Long categoriaId);
    boolean existsByNomeAndAtivoTrue(String nome);

    @Query("SELECT c, (COUNT(d) > 0) " +
            "FROM CategoriaDespesa c " +
            "LEFT JOIN Despesa d ON d.categoria.id = c.id " +
            "GROUP BY c")
    List<Object[]> findAllWithDespesaFlag();
}
