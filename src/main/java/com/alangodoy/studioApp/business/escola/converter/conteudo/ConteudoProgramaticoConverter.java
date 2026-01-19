package com.alangodoy.studioApp.business.escola.converter.conteudo;


import com.alangodoy.studioApp.business.escola.dto.in.conteudo.ConteudoProgramaticoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.conteudo.DisciplinaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.ConteudoProgramaticoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DisciplinaResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DocumentoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.ConteudoProgramatico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Disciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Documento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConteudoProgramaticoConverter {

    private final DisciplinaConverter disciplinaConverter;
    private final DocumentoConverter documentoConverter;


    public ConteudoProgramatico toCPEntity(ConteudoProgramaticoRequestDTO dto, Instrumento instrumento) {

        ConteudoProgramatico conteudo = new ConteudoProgramatico();
        conteudo.setInstrumento(instrumento);

        // Verifica se a lista de disciplinas é nula ou vazia
        Set<Disciplina> disciplinas = Collections.emptySet();

        if (dto.getDisciplinas() != null && !dto.getDisciplinas().isEmpty()) {
            disciplinas = dto.getDisciplinas().stream()
                    .map(disciplinaDTO -> {
                        Disciplina disciplina = new Disciplina();
                        disciplina.setNome(disciplinaDTO.getNome());
                        disciplina.setDescricao(disciplinaDTO.getDescricao());
                        disciplina.setOrdem(disciplinaDTO.getOrdem());
                        disciplina.setAtivo(disciplinaDTO.getAtivo());
                        disciplina.setStatus(disciplinaDTO.getStatus() == null ? StatusSoft.CRIADO : disciplinaDTO.getStatus());
                        disciplina.setConteudo(conteudo);

                        // Verifica se a lista de tópicos é nula ou vazia
                        Set<Topico> topicos = Collections.emptySet();

                        if (disciplinaDTO.getTopicos() != null && !disciplinaDTO.getTopicos().isEmpty()) {
                            topicos = disciplinaDTO.getTopicos().stream()
                                    .map(
                                            topicoDTO -> Topico.builder()
                                                    .id(topicoDTO.getId())
                                                    .nome(topicoDTO.getNome())
                                                    .ordem(topicoDTO.getOrdem())
                                                    .status(
                                                            topicoDTO.getStatus() == null
                                                                    ? StatusSoft.CRIADO
                                                                    : topicoDTO.getStatus()
                                                    )
                                                    .disciplina(disciplina)
                                                    .build())
                                    .collect(Collectors.toSet());
                        }
                        disciplina.setTopicos(topicos);
                        return disciplina;
                    }).collect(Collectors.toSet());
        }
        conteudo.setDisciplinas(disciplinas);
        return conteudo;
    }


    public ConteudoProgramatico toCPEntityResponse(ConteudoProgramaticoResponseDTO dto) {
        Instrumento instrumento = new Instrumento();
        ConteudoProgramatico conteudo = new ConteudoProgramatico();
        conteudo.setInstrumento(instrumento);

        // Verifica se a lista de disciplinas é nula ou vazia
        Set<Disciplina> disciplinas = Collections.emptySet();

        if (dto.getDisciplinas() != null && !dto.getDisciplinas().isEmpty()) {
            disciplinas = dto.getDisciplinas().stream()
                    .map(disciplinaDTO -> {
                        Disciplina disciplina = new Disciplina();
                        disciplina.setNome(disciplinaDTO.getNome());
                        disciplina.setDescricao(disciplinaDTO.getDescricao());
                        disciplina.setOrdem(disciplinaDTO.getOrdem());
                        disciplina.setAtivo(disciplinaDTO.getAtivo());
                        disciplina.setStatus(disciplinaDTO.getStatus() == null ? StatusSoft.CRIADO : disciplinaDTO.getStatus());
                        disciplina.setConteudo(conteudo);


                        // Verifica se a lista de tópicos é nula ou vazia
                        Set<Topico> topicos = Collections.emptySet();

                        if (disciplinaDTO.getTopicos() != null && !disciplinaDTO.getTopicos().isEmpty()) {
                            topicos = disciplinaDTO.getTopicos().stream()
                                    .map(topicoDTO -> {
                                        Topico topico = new Topico();
                                        topico.setId(topicoDTO.getId());
                                        topico.setNome(topicoDTO.getNome());
                                        topico.setOrdem(topicoDTO.getOrdem());
                                        topico.setStatus(topicoDTO.getStatus() == null ? StatusSoft.CRIADO : topicoDTO.getStatus());
                                        topico.setDisciplina(disciplina);

                                        if (topicoDTO.getDocs() != null && !topicoDTO.getDocs().isEmpty()) {
                                            List<Documento> docs = topicoDTO.getDocs().stream()
                                                    .map(documentoDTO -> {
                                                        Documento documento = new Documento();
                                                        documento.setId(documentoDTO.getId());
                                                        documento.setNome(documentoDTO.getNome());
                                                        documento.setCaminho(documentoDTO.getCaminho());
                                                        documento.setTamanho(documentoDTO.getTamanho());
                                                        documento.setTipo(documentoDTO.getTipo());
                                                        return documento;
                                                    })
                                                    .toList();

                                            topico.setDocs(docs);
                                        }

                                        return topico;
                                    })
                                    .collect(Collectors.toSet());
                        }
                        disciplina.setTopicos(topicos);
                        return disciplina;
                    }).collect(Collectors.toSet());
        }
        conteudo.setDisciplinas(disciplinas);
        return conteudo;
    }


    public ConteudoProgramaticoResponseDTO toCPDTO(ConteudoProgramatico conteudo) {
        log.info("Disciplinas carregadas: {}", conteudo.getDisciplinas().size());
        ConteudoProgramaticoResponseDTO dto = new ConteudoProgramaticoResponseDTO();
        dto.setId(conteudo.getId());
        dto.setStatus(conteudo.getStatus() == null ? StatusSoft.CRIADO : conteudo.getStatus());
        dto.setAtivo(conteudo.getAtivo());


        // Se o instrumento tem ID ou algum campo relevante para o DTO
        if (conteudo.getInstrumento() != null) {
            dto.setInstrumentoNome(conteudo.getInstrumento().getNome());
            // Ou pode criar um InstrumentoDTO simples se necessário
        }

        // Convertendo as disciplinas
        List<DisciplinaResponseDTO> disciplinaDTOs = conteudo.getDisciplinas().stream()
                .filter(Disciplina::getAtivo)
                .map(disciplina -> {
                    DisciplinaResponseDTO disciplinaDTO = new DisciplinaResponseDTO();
                    disciplinaDTO.setId(disciplina.getId());
                    disciplinaDTO.setNome(disciplina.getNome());
                    disciplinaDTO.setDescricao(disciplina.getDescricao());
                    disciplinaDTO.setOrdem(disciplina.getOrdem());
                    disciplinaDTO.setAtivo(disciplina.getAtivo());
                    disciplinaDTO.setStatus(disciplina.getStatus() == null ? StatusSoft.CRIADO : disciplina.getStatus());
                    log.info("Topicos em {}: {}", disciplina.getNome(), disciplina.getTopicos().size());

                    // Convertendo os tópicos
                    Set<TopicoResponseDTO> topicoDTOs = disciplina.getTopicos().stream()
                            .filter(Topico::getAtivo)
                            .map(topico -> {
                                TopicoResponseDTO topicoDTO = new TopicoResponseDTO();
                                topicoDTO.setId(topico.getId());
                                topicoDTO.setNome(topico.getNome());
                                topicoDTO.setOrdem(topico.getOrdem());
                                topicoDTO.setStatus(topico.getStatus() == null ? StatusSoft.CRIADO : topico.getStatus());
                                topicoDTO.setAtivo(topico.getAtivo());

                                List<DocumentoResponseDTO> docsDTO = topico.getDocs() != null
                                        ? topico.getDocs().stream()
                                        .map(doc -> {
                                            DocumentoResponseDTO dtoD = new DocumentoResponseDTO();
                                            dtoD.setId(doc.getId());
                                            dtoD.setNome(doc.getNome());
                                            dtoD.setCaminho(doc.getCaminho());
                                            dtoD.setTipo(doc.getTipo());
                                            dtoD.setAtivo(doc.getAtivo());
                                            dtoD.setTamanho(doc.getTamanho());
                                            return dtoD;
                                        })
                                        .toList()
                                        : List.of();

                                log.info("Docs em tópico {}: {}", topico.getId(), docsDTO.size());
                                topicoDTO.setDocs(docsDTO);
                                return topicoDTO;


                            })
                            .collect(Collectors.toSet());

                    disciplinaDTO.setTopicos(topicoDTOs);
                    return disciplinaDTO;
                })
                        .

                toList();

        dto.setDisciplinas(disciplinaDTOs);
        return dto;
    }


    public Set<ConteudoProgramaticoResponseDTO> toCPDTOList(Set<ConteudoProgramatico> conteudos) {
        return conteudos.stream()
                .map(this::toCPDTO)
                .collect(Collectors.toSet());
    }

    public Set<ConteudoProgramatico> toCPEntityList(Set<ConteudoProgramaticoResponseDTO> conteudos) {
        return conteudos.stream()
                .map(this::toCPEntityResponse)
                .collect(Collectors.toSet());
    }


    public Instrumento toInstrumentoRequestEntity(InstrumentoRequestDTO dto) {
        return Instrumento.builder()
                .id(dto.getId())
                .nome(dto.getNome())
                .build();
    }


    public void updateFromDTO(ConteudoProgramaticoRequestDTO dto, ConteudoProgramatico entity) {

        entity.setInstrumento(toInstrumentoRequestEntity(dto.getInstrumento()));

        // Atualiza disciplinas existentes ou adiciona novas
        Map<Long, DisciplinaRequestDTO> dtoDisciplinas = dto.getDisciplinas().stream()
                .filter(d -> d.getId() != null)
                .collect(Collectors.toMap(DisciplinaRequestDTO::getId, Function.identity()));

        // Atualiza ou remove disciplinas
        Iterator<Disciplina> iterator = entity.getDisciplinas().iterator();
        while (iterator.hasNext()) {
            Disciplina disciplina = iterator.next();
            if (dtoDisciplinas.containsKey(disciplina.getId())) {
                updateDisciplinaFromDTO(dtoDisciplinas.get(disciplina.getId()), disciplina);
                dtoDisciplinas.remove(disciplina.getId());
            } else {
                iterator.remove();
            }
        }

        // Adiciona novas disciplinas
        dto.getDisciplinas().stream()
                .filter(d -> d.getId() == null)
                .map(disciplinaConverter::toDisciplinaEntity)
                .forEach(entity.getDisciplinas()::add);
    }

    private void updateDisciplinaFromDTO(DisciplinaRequestDTO dto, Disciplina entity) {
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());

    }

}
