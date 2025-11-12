package com.alangodoy.studioApp.business.loja.dto.out;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MetricaDeEstoqueDTO {

    private Double valorTotalEstoque;
    private Integer totalProdutos;
    private Integer produtosEstoqueBaixo;
    private Integer produtosForaEstoque;

    // Construtor para a query - ORDEM É FUNDAMENTAL!
    public MetricaDeEstoqueDTO(Integer estoqueBaixo, Integer totalProdutos,
                               Integer foraEstoque, Double valorTotalEstoque) {
        this.produtosEstoqueBaixo = estoqueBaixo != null ? estoqueBaixo : 0;
        this.totalProdutos = totalProdutos != null ? totalProdutos : 0;
        this.produtosForaEstoque = foraEstoque != null ? foraEstoque : 0;
        this.valorTotalEstoque = valorTotalEstoque != null ? valorTotalEstoque : 0.0;
    }




}