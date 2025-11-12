package com.alangodoy.studioApp.business.prestacoesServicos.converters.receita;


import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.CategoriaDespesaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.CategoriaDespesa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CategoriaDespesaConverter {

    public CategoriaDespesaResponseDTO toDTO(CategoriaDespesa categoriaDespesas) {
        CategoriaDespesaResponseDTO dto = new CategoriaDespesaResponseDTO();
        dto.setId(categoriaDespesas.getId());
        dto.setNome(categoriaDespesas.getNome());
        dto.setDescricao(categoriaDespesas.getDescricao());
        dto.setAtivo(categoriaDespesas.getAtivo());
        dto.setStatus(categoriaDespesas.getStatus());

        return dto;
    }

}
