package com.alangodoy.studioApp.business.escola.dto.in.aluno;

import com.alangodoy.studioApp.business.escola.dto.out.aluno.ProfessorResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlunoInstrumentoMatriculaRequestDTO {

    private Long id;
    @NotNull
    private Long instrumentoId;
    private Long numeroMatricula;
    private LocalDate dataMatricula;
    private InstrumentoResponseDTO instrumento;

    private  Long alunoId;

    @NotNull
    private Long professorId;

    private ProfessorResponseDTO professor;

    @NotNull
    private DayOfWeek diaSemanaAula;

    @NotNull
    private LocalTime horarioAula;

}

