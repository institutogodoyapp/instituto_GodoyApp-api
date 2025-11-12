package com.alangodoy.studioApp.business.escola.dto.in.conteudo;


import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ConteudoProgramaticoRequestDTO {

    private Long id;
    @NotNull
    private Long instrumentoId;
    private String instrumentoNome;
    private InstrumentoRequestDTO instrumento;
    private StatusSoft status;

    @Valid
    private List<DisciplinaRequestDTO> disciplinas;

    // Getters e Setters
}

