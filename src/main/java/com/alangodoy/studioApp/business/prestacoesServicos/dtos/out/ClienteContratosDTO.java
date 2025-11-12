package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClienteContratosDTO {
    private Long id;
    private String nome;
    private String email;
    private List<ItemContratadoDTO> itensContratados;
    private Double totalGasto;
    private Integer totalItensContratados;

    // Construtor para a query - ORDEM É FUNDAMENTAL!
    public ClienteContratosDTO(String nome, String email,
                               List<ItemContratadoDTO> itensContratados, Double totalGasto, Integer totalItensContratados) {
        this.nome = nome != null ? nome : "";
        this.email = email != null ? email : "";
        this.itensContratados = itensContratados != null ? itensContratados : new ArrayList<>();
        this.totalGasto = totalGasto != null ? totalGasto : 0.0;
        this.totalItensContratados = totalItensContratados != null ? totalItensContratados : 0;
    }
}

