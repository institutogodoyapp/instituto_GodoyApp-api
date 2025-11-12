package com.alangodoy.studioApp.business.escola.dto.out.receita;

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
