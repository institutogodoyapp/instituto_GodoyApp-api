package com.alangodoy.studioApp.business.escola.converter.conteudo;

import com.alangodoy.studioApp.business.escola.dto.in.conteudo.DocumentoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DocumentoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Documento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DocumentoConverter {



    public DocumentoResponseDTO docsToResponseDTO(Documento docs) {
        if (docs == null) {
            return null;
        }

        return DocumentoResponseDTO.builder()
                .id(docs.getId())
                .nome(docs.getNome())
                .caminho(docs.getCaminho())
                .tamanho(docs.getTamanho())
                .ativo(docs.getAtivo() != null ? docs.getAtivo() : true)
                .tipo(docs.getTipo())
                .build();
    }



    public Documento docsToEntity(DocumentoRequestDTO docs) {
        if (docs == null) {
            return null;
        }

        return Documento.builder()
                .id(docs.getId())
                .nome(docs.getNome())
                .caminho(docs.getCaminho())
                .tamanho(docs.getTamanho())
                .tipo(docs.getTipo())
                .build();
    }



    public Documento docsToEntityResponse(DocumentoResponseDTO docs) {
        if (docs == null) {
            return null;
        }

        return Documento.builder()
                .id(docs.getId())
                .nome(docs.getNome())
                .caminho(docs.getCaminho())
                .tamanho(docs.getTamanho())
                .tipo(docs.getTipo())
                .build();
    }


    public List<DocumentoResponseDTO> docsToResponseDTOList(List<Documento> docs) {
        if (docs == null) {
            return null;
        }
        return docs.stream()
                .map(this::docsToResponseDTO)
                .toList();
    }

    public List<Documento> docsToEntityList(List<DocumentoRequestDTO> docs) {
        if (docs == null) {
            return null;
        }
        return docs.stream()
                .map(this::docsToEntity)
                .toList();
    }

    public List<Documento> docsToEntityResponseList(List<DocumentoResponseDTO> docs) {
        if (docs == null) {
            return null;
        }
        return docs.stream()
                .map(this::docsToEntityResponse)
                .toList();
    }


    private TopicoResponseDTO toTopicoDTO(Topico topico) {
        return TopicoResponseDTO.builder()
                .id(topico.getId())
                .nome(topico.getNome())
                .ordem(topico.getOrdem())
                .status(topico.getStatus() == null ? StatusSoft.CRIADO : topico.getStatus())
                .ativo(topico.getAtivo())
                .docs(docsToResponseDTOList(topico.getDocs()))
                .build();

    }
}
