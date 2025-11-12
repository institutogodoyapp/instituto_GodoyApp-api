package com.alangodoy.studioApp.business.escola.dto.out.progresso;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusProgresso;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProgressoAlunoResumoResponseDTO {
    private Long id;
    private Long instrumentoId;
    private String instrumentoNome;
    private StatusProgresso status;


    private LocalDate dataInicio;

    private BigDecimal progressoGeral;
    private LocalDateTime ultimaAtualizacao;
    private Integer totalDisciplinas;
    private Integer disciplinasConcluidas;
}
