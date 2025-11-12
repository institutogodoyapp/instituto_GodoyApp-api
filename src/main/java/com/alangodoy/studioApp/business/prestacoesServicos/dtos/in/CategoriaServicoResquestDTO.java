package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaServicoResquestDTO {
    private Long id;
    private String nome;
    private String descricao;
    private boolean ativo;
    private LocalDate dataCriacao;
    private Integer servicosCount;
}

