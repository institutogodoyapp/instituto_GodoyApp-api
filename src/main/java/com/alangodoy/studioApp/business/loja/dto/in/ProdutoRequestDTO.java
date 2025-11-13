package com.alangodoy.studioApp.business.loja.dto.in;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProdutoRequestDTO {
    private Long id;
    private String nome;

    private String descricao;
    private BigDecimal custo;
    private BigDecimal precoVenda;
    private Integer quantidadeEstoque;
    private Long fornecedorId;
    private LocalDate dataCadastro;
    private FornecedorRequestDTO fornecedor;
    private String sku;
    private Integer estoqueMinimo;
}
