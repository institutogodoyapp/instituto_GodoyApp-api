package com.alangodoy.studioApp.business.escola.dto.out.aluno;

import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfessorResponseDTO {


    private Long id;
    private String nome;
    private Long instrumentoId;
    private String cpf;
    private String email;
    private StatusSoft statusEntity;
    @Builder.Default
    private Boolean ativo = true;
    private String telefone;
    @Builder.Default
    private Set<InstrumentoResponseDTO> instrumentos = new HashSet<>();
    private Set<Long> instrumentosIds;

    @Builder.Default
    private Set<AlunoResponseDTO> alunos = new HashSet<>();
}
