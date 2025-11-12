package com.alangodoy.studioApp.business.escola.dto.in.conteudo;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DisciplinaRequestDTO {


    private Long id;

    @NotBlank(message = "Nome da disciplina é obrigatório")
    private String nome;

    private String descricao;
    @NotNull
    private Integer ordem;

    private Long conteudoId;

    private Long instrumentoId;
    private StatusSoft status;

    @Valid
    private List<TopicoRequestDTO> topicos;

    private Boolean ativo;

    // Getters e Setters

}
