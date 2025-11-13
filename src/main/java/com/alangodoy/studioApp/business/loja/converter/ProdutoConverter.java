package com.alangodoy.studioApp.business.loja.converter;


import com.alangodoy.studioApp.business.loja.dto.in.ProdutoRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.out.FornecedorResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.ProdutoResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Fornecedor;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Produto;
import org.springframework.stereotype.Component;


@Component
public class ProdutoConverter {
    public ProdutoResponseDTO toDTO(Produto produto) {

        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(produto.getId());
        dto.setEstoqueMinimo(produto.getEstoqueMinimo());
        dto.setSku(produto.getSku());
        dto.setNome(produto.getNome());
        dto.setDescricao(produto.getDescricao());
        dto.setCusto(produto.getCusto());
        dto.setPrecoVenda(produto.getPrecoVenda());
        dto.setFornecedorId(produto.getFornecedor().getId());
        dto.setDataCadastro(produto.getDataCadastro());
        dto.setFornecedor(toFornecedorDTO(produto.getFornecedor()));
        dto.setQuantidadeEstoque(produto.getQuantidadeEstoque());
        return dto;
    }

    public Produto toEntity(ProdutoRequestDTO dto, Fornecedor fornecedor) {
        Produto produto = new Produto();
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setSku(dto.getSku());
        produto.setCusto(dto.getCusto());
        produto.setPrecoVenda(dto.getPrecoVenda());
        produto.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        produto.setDataCadastro(dto.getDataCadastro());
        produto.setEstoqueMinimo(dto.getEstoqueMinimo());
        produto.setFornecedor(fornecedor); // Define o fornecedor aqui
        return produto;
    }

    public FornecedorResponseDTO toFornecedorDTO(Fornecedor fornecedor) {
        FornecedorResponseDTO dto = new FornecedorResponseDTO();
        dto.setNome(fornecedor.getNome());
        dto.setId(fornecedor.getId());
        dto.setProdutosEmEstoque(fornecedor.getProdutosEmEstoque());
        return dto;
    }
}

