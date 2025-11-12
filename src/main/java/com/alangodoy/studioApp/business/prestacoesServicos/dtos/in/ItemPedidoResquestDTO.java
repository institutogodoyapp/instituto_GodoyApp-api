package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in;


import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Pedido;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ItemPedidoResquestDTO {

    private Long id;
    private Long pedidoId;
    private Long servicoId;
    private String servicoNome;
    private Integer quantidade;
    private BigDecimal precoUnitario;

    // Getters e Setters
}
