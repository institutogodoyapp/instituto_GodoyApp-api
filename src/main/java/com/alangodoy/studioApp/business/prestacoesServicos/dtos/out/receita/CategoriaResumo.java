package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoriaResumo {

    private String categoria;
    private BigDecimal total;
}
