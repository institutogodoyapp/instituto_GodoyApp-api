package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "item_pedido")
public class ItemPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private Integer quantidade;
    private BigDecimal precoUnitario;

    @ManyToOne
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Builder.Default
    private Boolean ativo = true;

    @ManyToOne
    @JoinColumn(name = "servico_id", nullable = false)
    private ServicoMusical servico;

    // Getters e Setters
}
