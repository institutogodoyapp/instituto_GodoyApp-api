package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ItemContratadoDTO {
    private String servicoNome;
    private String categoria;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private LocalDateTime dataPedido;
    private StatusPedido status;
}
