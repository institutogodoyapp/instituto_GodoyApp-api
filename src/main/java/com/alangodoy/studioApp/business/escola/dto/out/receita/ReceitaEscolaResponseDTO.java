package com.alangodoy.studioApp.business.escola.dto.out.receita;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReceitaEscolaResponseDTO {

    private Long id;
    private double receitaTotal;
    private double custoTotal;
    private double lucroTotal;


    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataInicio;

    private LocalDate dataFim;
    private int totalMensalidades;
    private int mensalidadesPagas;
    private int mensalidadesPendentes;
    private List<CategoriaResumo> despesaPorCategoria;
}
