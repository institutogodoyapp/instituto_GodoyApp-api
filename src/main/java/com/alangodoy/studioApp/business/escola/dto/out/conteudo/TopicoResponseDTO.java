package com.alangodoy.studioApp.business.escola.dto.out.conteudo;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TopicoResponseDTO {


    private Long id;
    private String nome;
    private StatusSoft status;
    @Builder.Default
    private int ordem = 1;

    private Boolean ativo;


    // Getters e Setters
}

