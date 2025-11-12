package com.alangodoy.studioApp.business.prestacoesServicos.converters;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.CategoriaServicoResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.CategoriaServicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.CategoriaServico;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class CategoriaServicoConverter {


    public CategoriaServicoResponseDTO toDTO(CategoriaServico categoriaServico) {
        CategoriaServicoResponseDTO dto = new CategoriaServicoResponseDTO();
        dto.setId(categoriaServico.getId());
        dto.setNome(categoriaServico.getNome());
        dto.setDescricao(categoriaServico.getDescricao());
        dto.setAtivo(categoriaServico.getAtivo());
        dto.setDataCriacao(categoriaServico.getDataCriacao());
        dto.setServicosCount(dto.getServicosCount());
        return dto;
    }

    public CategoriaServico toEntity(CategoriaServicoResponseDTO dto) {
        CategoriaServico categoria = new CategoriaServico();
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setAtivo(dto.isAtivo());
        return categoria;
    }

    public CategoriaServico toEntityFromCreate(CategoriaServicoResquestDTO dto) {
        CategoriaServico categoria = new CategoriaServico();
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setAtivo(dto.isAtivo());
        return categoria;
    }

}
