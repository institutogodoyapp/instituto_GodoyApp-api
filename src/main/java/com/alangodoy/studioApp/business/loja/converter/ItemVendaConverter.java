package com.alangodoy.studioApp.business.loja.converter;



import com.alangodoy.studioApp.business.loja.dto.out.ItemVendaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.ItemVenda;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Produto;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Venda;
import org.springframework.stereotype.Component;


@Component
public class ItemVendaConverter {
    public ItemVendaResponseDTO toDTO(ItemVenda item) {
        ItemVendaResponseDTO dto = new ItemVendaResponseDTO();
        dto.setProdutoNome(item.getProduto().getNome());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }

    public ItemVenda toEntity(ItemVendaResponseDTO dto, Venda venda, Produto produto) {
        ItemVenda item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setQuantidade(dto.getQuantidade());
        item.setPrecoUnitario(dto.getPrecoUnitario());
        item.setSubtotal(dto.getSubtotal());
        return item;
    }
}