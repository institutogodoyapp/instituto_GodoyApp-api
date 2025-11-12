package com.alangodoy.studioApp.business.escola.converter.receita;

import com.alangodoy.studioApp.business.escola.dto.out.receita.DespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.DespesasEscola;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor

public class DespesasEscolaConverter {

    public DespesasEscolaResponseDTO toDTO(DespesasEscola despesa) {
        DespesasEscolaResponseDTO dto = new DespesasEscolaResponseDTO();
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
