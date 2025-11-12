package com.alangodoy.studioApp.business.prestacoesServicos.converters;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.ServicoMusicalResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ServicoMusicalResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ServicoMusical;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ServicoMusicalConverter {

    private final CategoriaServicoConverter categoriaServicoConverter;

    public ServicoMusicalResponseDTO toDTO(ServicoMusical servico) {
        ServicoMusicalResponseDTO dto = new ServicoMusicalResponseDTO();
        dto.setCategoriaId(servico.getCategoria().getId());
        dto.setId(servico.getId());
        dto.setNome(servico.getNome());
        dto.setDescricao(servico.getDescricao());
        dto.setPrecoHora(servico.getPrecoHora());
        dto.setHorasEstimadas(servico.getHorasEstimadas());
        dto.setObservacao(servico.getObservacao() != null && !servico.getObservacao().isEmpty() ? servico.getObservacao() : "");
        dto.setAtivo(servico.getAtivo());
        dto.setCategoria(categoriaServicoConverter.toDTO(servico.getCategoria()));
        dto.setCategoriaNome(servico.getCategoria().getNome());
        return dto;
    }

    public ServicoMusical toEntity(ServicoMusicalResquestDTO dto) {
        ServicoMusical servico = new ServicoMusical();
        servico.setNome(dto.getNome());
        servico.setDescricao(dto.getDescricao());
        servico.setPrecoHora(dto.getPrecoHora());
        servico.setHorasEstimadas(dto.getHorasEstimadas());
        servico.setObservacao(dto.getObservacao());
        servico.setAtivo(dto.getAtivo());
        return servico;
    }


}
