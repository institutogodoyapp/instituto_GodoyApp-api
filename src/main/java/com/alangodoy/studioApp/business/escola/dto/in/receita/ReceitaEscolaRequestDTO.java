package com.alangodoy.studioApp.business.escola.dto.in.receita;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReceitaEscolaRequestDTO {

    private double receitaTotal;
    private double custoTotal;
    private double lucroTotal;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private int totalMensalidades;
    private int mensalidadesPagas;
    private int mensalidadesPendentes;
    private StatusSoft status;
}
