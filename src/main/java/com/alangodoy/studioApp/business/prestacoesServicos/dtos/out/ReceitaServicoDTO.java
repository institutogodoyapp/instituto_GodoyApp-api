package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

public class ReceitaServicoDTO {

    private Double receitaTotal;
    private Double despesas;
    private Double Saldo;

    public ReceitaServicoDTO(Double receitaTotal, Double despesas, Double saldo) {
        this.receitaTotal = receitaTotal;
        this.despesas = despesas;
        this.Saldo = saldo;
    }
}
