package com.alangodoy.studioApp.business.escola.converter.instrumento;


import com.alangodoy.studioApp.business.escola.converter.conteudo.ConteudoProgramaticoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class InstrumentoConverter {

    private final ConteudoProgramaticoConverter conteudoProgramaticoConverter;

    public Instrumento toInstrumentoEntity(InstrumentoRequestDTO dto) {
        if (dto == null) return null;

        return Instrumento.builder()
                .id(dto.getId())
                .nome(dto.getNome())
                .tipo(dto.getTipo())
                .ativo(dto.getAtivo())
                .quantidadeDeAluno(dto.getQuantidadeDeAluno() != null ?
                        dto.getQuantidadeDeAluno() : 0)
                .statusEntity(dto.getStatusEntity() == null ?
                        StatusSoft.CRIADO : dto.getStatusEntity())
                .build();
    }


    public InstrumentoResponseDTO toInstrumentoDTO(Instrumento entity) {
        if (entity == null) return null;
        return InstrumentoResponseDTO.builder()
                .id(entity.getId())
                .nome(entity.getNome())
                .tipo(entity.getTipo())
                .ativo(entity.isAtivo())
                .conteudoProgramatico(
                        conteudoProgramaticoConverter.toCPDTOList(
                                entity.getConteudoProgramatico()
                        )
                )
                .quantidadeDeAluno(entity.getQuantidadeDeAluno())
                .statusEntity(
                        entity.getStatusEntity() == null
                                ? StatusSoft.CRIADO
                                : entity.getStatusEntity()
                )
                .build();
    }

    public InstrumentoRequestDTO toInstrumentoRequestDTO(Instrumento entity) {
        if (entity == null) return null;
        InstrumentoRequestDTO dto = new InstrumentoRequestDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setTipo(entity.getTipo());
        dto.setAtivo(entity.isAtivo());
        dto.setConteudoProgramatico(conteudoProgramaticoConverter.toCPDTOList(entity.getConteudoProgramatico()));
        dto.setQuantidadeDeAluno(entity.getQuantidadeDeAluno());

        return dto;
    }


    public List<InstrumentoResponseDTO> toDTOList(List<Instrumento> instrumentos) {
        return instrumentos.stream()
                .map(this::toInstrumentoDTO)
                .toList();
    }


}







