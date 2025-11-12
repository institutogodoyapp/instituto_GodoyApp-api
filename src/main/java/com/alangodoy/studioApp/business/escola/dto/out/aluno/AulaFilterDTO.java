package com.alangodoy.studioApp.business.escola.dto.out.aluno;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusAula;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AulaFilterDTO {

    private Long alunoId;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private DayOfWeek diaSemana;
    private StatusAula status;

    // getters e setters
}
