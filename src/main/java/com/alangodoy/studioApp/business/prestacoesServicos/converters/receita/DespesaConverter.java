package com.alangodoy.studioApp.business.prestacoesServicos.converters.receita;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.DespesaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.Despesa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor

public class DespesaConverter {

    public DespesaResponseDTO toDTO(Despesa despesa) {
        DespesaResponseDTO dto = new DespesaResponseDTO();
        dto.setDescricao(despesa.getDescricao());
        dto.setValor(despesa.getValor());
        dto.setData(despesa.getData());
        dto.setCategoriaNome(despesa.getCategoria().getNome()); // Adicione este campo no DTO
        dto.setAtivo(despesa.isAtivo());
        dto.setId(despesa.getId());
        dto.setCategoriaId(despesa.getCategoria().getId());
        dto.setStatus(despesa.getStatus());
        return dto;
    }
}
