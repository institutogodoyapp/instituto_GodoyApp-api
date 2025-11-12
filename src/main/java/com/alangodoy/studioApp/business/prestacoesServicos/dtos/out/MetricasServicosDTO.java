package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class MetricasServicosDTO {

   private Integer totalServicos;
   private Integer clientes;
   private Double faturamentoTotalAnual;

    public MetricasServicosDTO(Integer totalServicos, Integer clientes, Double faturamentoTotalAnual) {
        this.totalServicos = totalServicos != null ? totalServicos.intValue() : 0;
        this.clientes = clientes != null ? clientes.intValue() : 0;
        this.faturamentoTotalAnual = faturamentoTotalAnual != null ? faturamentoTotalAnual.doubleValue() : 0.0;
    }
}
