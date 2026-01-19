package com.alangodoy.studioApp.business.escola.dto.in.conteudo;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TopicoRequestDTO {

    private Long id;

    private Long disciplinaId;

    private String nome;
    private StatusSoft status;

    private Boolean ativo;
    @Min(value = 1, message = "Ordem deve ser no mínimo 1")
    @Builder.Default
    private int ordem = 1;

    private List<DocumentoRequestDTO> docs;


    // Getters e Setters
}

