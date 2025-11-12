package com.alangodoy.studioApp.business.prestacoesServicos.converters;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ItemPedidoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.PedidoResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ItemPedido;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Pedido;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PedidoConverter {


        public PedidoResponseDTO toDTO(Pedido pedido) {
            return PedidoResponseDTO.builder()
                    .id(pedido.getId())
                    .numeroPedido(pedido.getNumeroPedido())
                    .valorTotal(pedido.getValorTotal())
                    .dataPedido(pedido.getDataPedido())
                    .status(pedido.getStatus())
                    .dataEntrega(pedido.getDataEntrega())
                    .previsaoEntrega(pedido.getPrevisaoEntrega())
                    .observacao(pedido.getObservacao())
                    .ClienteId(pedido.getCliente().getId())
                    .clienteNome(pedido.getCliente().getNome())
                    .itens(converterItens(pedido.getItens()))
                    .build();
        }



        private List<ItemPedidoResponseDTO> converterItens(List<ItemPedido> itens) {
            if (itens == null || itens.isEmpty()) return Collections.emptyList();

            return itens.stream()
                    .map(this::converterItem)
                    .collect(Collectors.toList());
        }

        private ItemPedidoResponseDTO converterItem(ItemPedido item) {
            return ItemPedidoResponseDTO.builder()
                    .id(item.getId())
                    .quantidade(item.getQuantidade())
                    .precoUnitario(item.getPrecoUnitario())
                    .servicoNome(item.getServico().getNome() != null ?
                            item.getServico().getNome() : "")
                    .servicoId(item.getServico().getId())
                    .pedidoId(item.getPedido().getId())
                    .build();
        }




    

 /*   public Pedido toEntity(PedidoDTO dto) {
        Pedido pedido = new Pedido();
        // Mapear campos
        return pedido;
    }

  */
}
