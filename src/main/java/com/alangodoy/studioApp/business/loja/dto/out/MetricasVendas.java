package com.alangodoy.studioApp.business.loja.dto.out;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class MetricasVendas {

    private Double faturamentoTotalAnual;
    private Integer vendasRealizadas;


    public MetricasVendas(Integer vendasRealizadas, Double faturamentoTotalAnual) {
        this.vendasRealizadas = vendasRealizadas != null ? vendasRealizadas : 0;
        this.faturamentoTotalAnual = faturamentoTotalAnual != null ? faturamentoTotalAnual : 0.0;
    }

}
