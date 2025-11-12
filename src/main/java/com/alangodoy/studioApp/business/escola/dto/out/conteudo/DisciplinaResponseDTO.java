package com.alangodoy.studioApp.business.escola.dto.out.conteudo;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DisciplinaResponseDTO {


    private Long id;
    private String nome;
    private String descricao;
    private StatusSoft status;
    private Integer ordem;
    private Set<TopicoResponseDTO> topicos;
    private Boolean ativo;

    // Getters e Setters

}
