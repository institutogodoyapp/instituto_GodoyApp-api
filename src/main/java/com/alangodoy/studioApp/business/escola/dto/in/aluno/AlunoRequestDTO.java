package com.alangodoy.studioApp.business.escola.dto.in.aluno;


import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;


import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlunoRequestDTO {



    @NotBlank
    @Size(max = 100)
    private String nome;


    @NotBlank // @CPF
    private String cpf;


    @Email
    @NotBlank
    private String email;

    private String telefone;
    private String telefoneResponsavel;

    private BigDecimal valorMensalidade;
    private Integer vencimentoMensalidade;

    private Long mensalidadeId;
    @Builder.Default
    private Set<AulaRequestDTO> aulas = new HashSet<>();

    @Builder.Default
    private Set<MensalidadeRequestDTO> mensalidades = new HashSet<>();

    private StatusSoft statusEntity;

    private ProfessorRequestDTO professor;
    private boolean ativo;

    @Builder.Default
    // garante pelo menos 1 instrumento
    @Valid
    private List<AlunoInstrumentoMatriculaRequestDTO> instrumentos = new ArrayList<>();


    @Builder.Default
    private LocalDate dataCadastro = LocalDate.now();
}