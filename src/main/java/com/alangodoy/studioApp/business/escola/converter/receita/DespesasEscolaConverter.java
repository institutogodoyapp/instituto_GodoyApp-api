package com.alangodoy.studioApp.business.escola.converter.receita;

import com.alangodoy.studioApp.business.escola.dto.out.receita.DespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.DespesasEscola;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor

public class DespesasEscolaConverter {

    public DespesasEscolaResponseDTO toDTO(DespesasEscola despesa) {
        return DespesasEscolaResponseDTO.builder()
                .id(despesa.getId())
                .descricao(despesa.getDescricao())
                .valor(despesa.getValor())
                .data(despesa.getData())
                .categoriaId(despesa.getCategoria().getId())
                .status(despesa.getStatus())
                .categoriaNome(despesa.getCategoria().getNome())
                .ativo(despesa.isAtivo())
                .build();
    }
}
