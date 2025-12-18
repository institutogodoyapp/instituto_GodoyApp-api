package com.alangodoy.studioApp.business.escola.dto.out.aluno;


import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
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
public class AlunoResponseDTO {

    private Long id;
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
    private StatusSoft statusEntity;
    private BigDecimal valorMensalidade;
    private Integer vencimentoMensalidade;


    private boolean ativo;


    @Builder.Default
    private Set<AulaResponseDTO> aulas = new HashSet<>();

    @Builder.Default
    private Set<MensalidadeResponseDTO> mensalidades = new HashSet<>();

    @Builder.Default
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataCadastro = LocalDate.now();
    @Builder.Default
    @NotEmpty          // garante pelo menos 1 instrumento
    @Valid
    private List<AlunoInstrumentoMatriculaRequestDTO> instrumentos = new ArrayList<>();


}