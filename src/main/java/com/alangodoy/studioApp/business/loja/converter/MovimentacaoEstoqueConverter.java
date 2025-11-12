package com.alangodoy.studioApp.business.loja.converter;



import com.alangodoy.studioApp.business.loja.dto.out.MovimentacaoEstoqueResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.MovimentacaoEstoque;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Produto;
import org.springframework.stereotype.Component;


@Component
public class MovimentacaoEstoqueConverter {
    public MovimentacaoEstoqueResponseDTO toDTO(MovimentacaoEstoque movimentacao) {
        MovimentacaoEstoqueResponseDTO dto = new MovimentacaoEstoqueResponseDTO();
        dto.setProdutoNome(movimentacao.getProduto().getNome());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setTipo(movimentacao.getTipo());
        dto.setData(movimentacao.getData());
        return dto;
    }

    public MovimentacaoEstoque toEntity(MovimentacaoEstoqueResponseDTO dto, Produto produto) {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setProduto(produto);
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setTipo(dto.getTipo());
        movimentacao.setData(dto.getData());
        return movimentacao;
    }
}

