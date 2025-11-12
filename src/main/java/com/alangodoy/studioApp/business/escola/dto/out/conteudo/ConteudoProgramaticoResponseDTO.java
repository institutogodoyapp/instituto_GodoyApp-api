package com.alangodoy.studioApp.business.escola.dto.out.conteudo;


import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ConteudoProgramaticoResponseDTO {

    private InstrumentoRequestDTO instrumento;
    private StatusSoft status;
    private Long id;
    private Long instrumentoId;
    private String instrumentoNome;
    private List<DisciplinaResponseDTO> disciplinas;
    private Boolean ativo;


    // Getters e Setters
}

