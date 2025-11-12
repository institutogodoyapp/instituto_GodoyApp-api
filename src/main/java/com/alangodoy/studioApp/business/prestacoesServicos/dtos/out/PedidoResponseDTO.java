package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;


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
public class PedidoResponseDTO {

    private Long id;
    private String clienteNome;
    private Long ClienteId;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataPedido;
    private BigDecimal valorTotal;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataEntrega;

    private Boolean ativo;
    private LocalDate previsaoEntrega;
    private String numeroPedido;
    private StatusPedido status;
    private List<ItemPedidoResponseDTO> itens;
    private String observacao;

}
