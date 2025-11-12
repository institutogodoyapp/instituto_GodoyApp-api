package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServicoMusicalResponseDTO {
    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal precoHora;
    private Integer horasEstimadas;
    private Long categoriaId;
    private String categoriaNome;
    private String observacao;
    private Boolean ativo;
    private CategoriaServicoResponseDTO categoria;


    // Getters e Setters
}
