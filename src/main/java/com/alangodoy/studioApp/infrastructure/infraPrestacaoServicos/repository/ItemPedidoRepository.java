package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository;

import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {
}
