package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReceitaResponseDTO {



        private BigDecimal receitaTotal;
        private BigDecimal custoTotal;
        private BigDecimal lucroTotal;
        private LocalDate dataInicio;
        private LocalDate dataFim;
        private Integer pedidosConcluidos;
        private List<CategoriaResumo> despesaPorCategoria;


}
