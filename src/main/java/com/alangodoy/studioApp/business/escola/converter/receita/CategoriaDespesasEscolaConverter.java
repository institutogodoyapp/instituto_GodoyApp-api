package com.alangodoy.studioApp.business.escola.converter.receita;


import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaDespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CategoriaDespesasEscolaConverter {

    public CategoriaDespesasEscolaResponseDTO toDTO(CategoriaDespesasEscola categoriaDespesas) {
        CategoriaDespesasEscolaResponseDTO dto = new CategoriaDespesasEscolaResponseDTO();
        dto.setId(categoriaDespesas.getId());
        dto.setNome(categoriaDespesas.getNome());
        dto.setDescricao(categoriaDespesas.getDescricao());
        dto.setAtivo(categoriaDespesas.isAtivo());
        dto.setStatus(categoriaDespesas.getStatus());

        return dto;
    }

}
