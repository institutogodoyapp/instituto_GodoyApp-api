package com.alangodoy.studioApp.business.loja.dto.out;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProdutoResponseDTO {

    private Long id;
    private String nome;
    private String descricao;
    private BigDecimal custo;
    private BigDecimal precoVenda;
    private Integer quantidadeEstoque;
    private Long fornecedorId;
    private LocalDate dataCadastro;
    private String sku;
    private Integer estoqueMinimo;
    private FornecedorResponseDTO fornecedor;

}
