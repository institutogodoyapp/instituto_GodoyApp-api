package com.alangodoy.studioApp.business.loja.converter;

import com.alangodoy.studioApp.business.loja.dto.out.FornecedorResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.ItemVendaResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.VendaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Fornecedor;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Venda;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class VendaConverter {

    private final ItemVendaConverter itemVendaConverter;

    public VendaResponseDTO toDTO(Venda venda) {
        VendaResponseDTO dto = new VendaResponseDTO();
        dto.setId(venda.getId());
        dto.setData(venda.getData());
        dto.setValorTotal(venda.getValorTotal());
        dto.setClienteNome(venda.getClienteNome());
        List<ItemVendaResponseDTO> itensDTO = venda.getItens().stream()
                .map(itemVendaConverter::toDTO)
                .toList();
        dto.setItens(itensDTO);

        return dto;
    }



}

