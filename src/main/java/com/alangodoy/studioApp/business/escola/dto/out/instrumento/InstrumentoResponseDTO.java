package com.alangodoy.studioApp.business.escola.dto.out.instrumento;


import com.alangodoy.studioApp.business.escola.dto.out.conteudo.ConteudoProgramaticoResponseDTO;

import com.alangodoy.studioApp.infrastructure.enums.escola.InstrumentoTipo;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.util.HashSet;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InstrumentoResponseDTO {
    private Long id;
    private String nome;
    @Builder.Default
    private Boolean ativo = true;
    private StatusSoft statusEntity;
    private InstrumentoTipo tipo;
    @Builder.Default
    private Integer quantidadeDeAluno = 0;
    @Builder.Default
    private Set<ConteudoProgramaticoResponseDTO> conteudoProgramatico = new HashSet<>();
}
