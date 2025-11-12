package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.PedidoResponseDTO;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ItemPedidoResponseDTO {

    private Long id;
    private Long pedidoId;
    private Long servicoId;
    private String servicoNome;
    private Integer quantidade;
    private BigDecimal precoUnitario;

    // Getters e Setters
}
