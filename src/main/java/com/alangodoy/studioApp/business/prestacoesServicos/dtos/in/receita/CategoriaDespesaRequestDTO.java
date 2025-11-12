package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoriaDespesaRequestDTO {

    private Long id;
    private String nome;
    private String descricao;
    @Builder.Default
    private Boolean ativo = true;
    private StatusSoft status;

}
