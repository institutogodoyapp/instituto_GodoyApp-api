package com.alangodoy.studioApp.business.prestacoesServicos.converters;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ItemPedidoResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ItemPedido;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ItemPedidoConverter {



    public ItemPedidoResponseDTO toDTO(ItemPedido item) {
        ItemPedidoResponseDTO dto = new ItemPedidoResponseDTO();
        dto.setId(item.getId());
        dto.setPedidoId(item.getPedido().getId());
        dto.setServicoId(item.getServico().getId());
      dto.setServicoNome(item.getServico().getNome() == null ? "" : item.getServico().getNome());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        return dto;
    }



   /* public ItemPedido toEntity(ItemPedidoDTO dto) {
        ItemPedido item = new ItemPedido();
        item.setId(dto.getId());
        item.setPedido(dto.getPedido());
        item.setServicoId(dto.getServico().getId());
        item.setServicoNome(dto.getServico().getNome());
        item.setQuantidade(dto.getQuantidade());
        item.setPrecoUnitario(dto.getPrecoUnitario());
        return item;
    }

    */
}
