package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoriaDespesaResponseDTO {
    private Long id;
    private String nome;
    private String descricao;
    @Builder.Default
    private boolean ativo = true;
    private StatusSoft status;
    private boolean comDespesa;

}
