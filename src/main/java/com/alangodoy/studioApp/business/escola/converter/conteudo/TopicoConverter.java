package com.alangodoy.studioApp.business.escola.converter.conteudo;


import com.alangodoy.studioApp.business.escola.dto.in.conteudo.TopicoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TopicoConverter {

    private final DocumentoConverter documentoConverter;

    public TopicoResponseDTO toTopicoDTO(Topico topico) {
        return TopicoResponseDTO.builder()
                .id(topico.getId())
                .nome(topico.getNome())
                .ordem(topico.getOrdem())
                .status(topico.getStatus() == null ? StatusSoft.CRIADO : topico.getStatus())
                .ativo(topico.getAtivo())
                .docs(documentoConverter.docsToResponseDTOList(topico.getDocs()))
                .build();

    }

    public Topico toTopicoEntity(TopicoRequestDTO dto) {
        return Topico.builder()
                .id(dto.getId())
                .nome(dto.getNome())
                .ordem(dto.getOrdem())
                .status(dto.getStatus() == null ? StatusSoft.CRIADO : dto.getStatus())
                .ativo(dto.getAtivo())
                .docs(documentoConverter.docsToEntityList(dto.getDocs()))
                .build();

    }
}
