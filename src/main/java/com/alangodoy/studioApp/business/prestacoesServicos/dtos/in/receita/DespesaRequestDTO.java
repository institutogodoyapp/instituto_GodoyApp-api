package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DespesaRequestDTO {
    private Long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    @Builder.Default
    private Boolean ativo = true;
    private Long categoriaId;
    private String categoriaNome;
    private StatusSoft status;
}
