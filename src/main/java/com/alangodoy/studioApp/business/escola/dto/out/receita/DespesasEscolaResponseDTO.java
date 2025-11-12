package com.alangodoy.studioApp.business.escola.dto.out.receita;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DespesasEscolaResponseDTO {

    private Long id;
    private Long categoriaId;
    private String descricao;
    private BigDecimal valor;
    @Builder.Default
    private Boolean ativo = true;
    private StatusSoft status;

    private LocalDate data;
    private String categoriaNome;
}
