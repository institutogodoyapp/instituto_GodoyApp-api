package com.alangodoy.studioApp.business.escola.dto.in.aluno;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;


import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfessorRequestDTO {

    private Long id;

    @Size(max = 100)
    private String nome;

     // @CPF
    private String cpf;
    @Builder.Default
    private Boolean ativo = true;
    @Email
    private String email;
    private StatusSoft status;

   // @Pattern(regexp = "...")
    private String telefone;
    @Builder.Default
    private Set<Instrumento> instrumentos = new HashSet<>();
    private Long instrumentoId;
    @Builder.Default
    private Set<Long> instrumentosIds = new HashSet<>();
    @Builder.Default
    @JsonIgnore
    private Set<Aluno> alunos = new HashSet<>();
}
