package com.alangodoy.studioApp.business.escola.converter.aluno;


import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.ReposicaoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AulaResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.ProfessorResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.ConteudoProgramaticoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DisciplinaResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.*;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.ConteudoProgramatico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Disciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AulaConverter {

    public Aula toEntity(AulaResponseDTO dto) {
        if (dto == null) return null;

        return Aula.builder()
                .diaSemanaAula(dto.getDiaSemanaAula())
                .horarioAula(dto.getHorarioAula())
                .dataHora(dto.getDataHora())
                .duracao(dto.getDuracao())
                .observacoes(dto.getObservacoes())
                .status(dto.getStatus())
                .build();
    }

    public AulaResponseDTO toMatriculaDTO(Aula entity) {
        if (entity == null) return null;

        AulaResponseDTO dto = new AulaResponseDTO();
        dto.setId(entity.getId());
        dto.setDiaSemanaAula(entity.getDiaSemanaAula());
        dto.setTipoAula(entity.getTipoAula());
        dto.setAlunoNome(entity.getAluno().getNome());
        dto.setProfessorNome(entity.getProfessor().getNome());
        dto.setHorarioAula(entity.getHorarioAula());
        dto.setMatricula(toMatriculaDTO(entity.getAlunoInstrumento()));
        dto.setDataHora(entity.getDataHora());
        dto.setDuracao(entity.getDuracao());
        dto.setObservacoes(entity.getObservacoes());
        dto.setStatus(entity.getStatus());
        dto.setAlunoId(entity.getAluno().getId());
        dto.setProfessorId(entity.getProfessor().getId());
        if (entity.getReposicao() != null) {
            dto.setReposicaoId(entity.getReposicao().getId());
        }

        dto.setAlunoNomeAvulso(entity.getAlunoNomeAvulso());

        return dto;
    }

    public List<AulaResponseDTO> toDTOList(List<Aula> aulas) {
        return aulas.stream()
                .map(this::toMatriculaDTO)
                .toList();
    }

    public List<ReposicaoResponseDTO> toReposicaoDTOList(List<Reposicao> reposicoes) {
        return reposicoes.stream()
                .map(this::toReposicaoDTO)
                .toList();
    }

    public ReposicaoResponseDTO toReposicaoDTO(Reposicao reposicao) {
        ReposicaoResponseDTO dto = new ReposicaoResponseDTO();
        dto.setNovaDataHora(reposicao.getAulaReposicao().getDataHora());
        dto.setMotivo(reposicao.getMotivo());
        dto.setStatus(reposicao.getStatus());
        dto.setTipoAula(reposicao.getTipoAula());
        dto.setAlunoNome(reposicao.getAulaOriginal().getAluno().getNome());
        dto.setDataHoraAulaOriginal(reposicao.getAulaOriginal().getDataHora());
        dto.setDataSolicitacao(reposicao.getDataSolicitacao());
        dto.setId(reposicao.getId());
        // Adicione outros campos conforme necessário
        return dto;
    }

    private AlunoInstrumentoMatriculaRequestDTO toMatriculaDTO(AlunoInstrumento entity) {
        if (entity == null) return null;
        return AlunoInstrumentoMatriculaRequestDTO.builder()
                .id(entity.getId())
                .diaSemanaAula(entity.getDiaSemanaAula())
                .horarioAula(entity.getHorarioAula())
                .instrumento(toInstrumentoDTO(entity.getInstrumento()))
                .professor(toMatriculaDTO(entity.getProfessor()))
                .instrumentoId(entity.getInstrumento().getId())
                .professorId(entity.getProfessor().getId())
                .alunoId(entity.getAluno().getId())
                .build();
    }

    private InstrumentoResponseDTO toInstrumentoDTO(Instrumento entity) {
        if (entity == null) return null;
        InstrumentoResponseDTO dto = new InstrumentoResponseDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setTipo(entity.getTipo());

        dto.setAtivo(entity.isAtivo());
        dto.setConteudoProgramatico(toCPDTOList(entity.getConteudoProgramatico()));
        dto.setQuantidadeDeAluno(entity.getQuantidadeDeAluno());
        dto.setStatusEntity(entity.getStatusEntity() == null ? StatusSoft.CRIADO : entity.getStatusEntity());

        return dto;
    }

    private ProfessorResponseDTO toMatriculaDTO(Professor entity) {
        if (entity == null) return null;

        ProfessorResponseDTO dto = new ProfessorResponseDTO();
        dto.setId(entity.getId());
        dto.setInstrumentoId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setCpf(entity.getCpf());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        dto.setAtivo(entity.isAtivo());
        dto.setStatusEntity(entity.getStatusEntity() == null ? StatusSoft.CRIADO : entity.getStatusEntity());
        // Aqui está o ponto crucial:
        dto.setInstrumentos(
                entity.getInstrumentos().stream()
                        .map(this::toInstrumentoDTO) // transforma a entidade em DTO
                        .collect(Collectors.toSet())
        );
        dto.setInstrumentosIds(entity.getInstrumentos().stream()
                .map(Instrumento::getId)
                .collect(Collectors.toSet()));


        return dto;
    }

    private ConteudoProgramaticoResponseDTO toCPDTO(ConteudoProgramatico conteudo) {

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
                                return topicoDTO;
                            })
                            .collect(Collectors.toSet());

                    disciplinaDTO.setTopicos(topicoDTOs);
                    return disciplinaDTO;
                })
                .toList();

        dto.setDisciplinas(disciplinaDTOs);
        return dto;
    }


    private Set<ConteudoProgramaticoResponseDTO> toCPDTOList(Set<ConteudoProgramatico> conteudos) {
        return conteudos.stream()
                .map(this::toCPDTO)
                .collect(Collectors.toSet());
    }
}

