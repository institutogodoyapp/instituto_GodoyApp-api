package com.alangodoy.studioApp.business.escola.converter.receita;


import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaDespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CategoriaDespesasEscolaConverter {

    public CategoriaDespesasEscolaResponseDTO toDTO(CategoriaDespesasEscola categoriaDespesas) {
       return CategoriaDespesasEscolaResponseDTO.builder()
                .id(categoriaDespesas.getId())
                .nome(categoriaDespesas.getNome())
                .descricao(categoriaDespesas.getDescricao())
                .ativo(categoriaDespesas.isAtivo())
                .status(categoriaDespesas.getStatus())
                .build();
    }

}
