package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository;

import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByTelefone(String telefone);

    boolean existsByNome(String nome);

    @Query("SELECT COALESCE(SUM(p.valorTotal), 0) FROM Pedido p WHERE p.cliente.id = :clienteId AND p.status = 'ENTREGUE'")
    Double calcularTotalGasto(@Param("clienteId") Long clienteId);

    @Query("SELECT c FROM Cliente c WHERE c.ativo = true")
    List<Cliente> findAllAndAtivoTrue();
}

