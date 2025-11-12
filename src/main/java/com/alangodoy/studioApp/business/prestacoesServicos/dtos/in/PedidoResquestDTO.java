package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in;

import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PedidoResquestDTO {

    private Long id;
    private Long clienteId;
    private String clienteNome;
    private LocalDateTime dataPedido;
    private BigDecimal valorTotal;
    private String numeroPedido;
    private LocalDate dataEntrega;
    private LocalDate previsaoEntrega;

    private Boolean ativo;
    private StatusPedido status;
    private List<ItemPedidoResquestDTO> itens;
    private String observacao;

}
