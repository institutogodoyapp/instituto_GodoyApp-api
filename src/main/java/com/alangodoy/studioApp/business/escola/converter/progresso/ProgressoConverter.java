package com.alangodoy.studioApp.business.escola.converter.progresso;

import com.alangodoy.studioApp.business.escola.converter.conteudo.DisciplinaConverter;
import com.alangodoy.studioApp.business.escola.dto.out.progresso.ProgressoAlunoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.progresso.ProgressoDetalhadoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.progresso.ProgressoTopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusTopico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoDisciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoTopico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProgressoConverter {

    private final DisciplinaConverter disciplinaConverter;


    public ProgressoAlunoResponseDTO toProgressoAlunoDTO(ProgressoAluno entity) {
        if (entity == null) {
            return null;
        }

        ProgressoAlunoResponseDTO.ProgressoAlunoResponseDTOBuilder builder =
                ProgressoAlunoResponseDTO.builder()
                        .id(entity.getId());

        // Mapeamento do Aluno
        if (entity.getAluno() != null) {
            builder.alunoId(entity.getAluno().getId());
            builder.alunoNome(entity.getAluno().getNome());
        }

        // Mapeamento do Instrumento
        if (entity.getInstrumento() != null) {
            builder.instrumentoId(entity.getInstrumento().getId());
            builder.instrumentoNome(entity.getInstrumento().getNome());
            builder.instrumentoTipo(entity.getInstrumento().getTipo());
        }

        // Mapeamento dos campos básicos
        builder.status(entity.getStatus());
        builder.dataInicio(entity.getDataInicio());
        builder.ultimaAtualizacao(LocalDate.from(entity.getUltimaAtualizacao()));
        builder.percentualConclusao(entity.getPercentualConclusao());


        // Mapeamento das disciplinas
        if (entity.getDisciplinas() != null) {
            builder.disciplinas(entity.getDisciplinas().stream()
                    .map(disciplinaConverter::toDisciplinaPoDTO)
                    .toList());
        }

        return builder.build();
    }

    public ProgressoTopicoResponseDTO toProgressoTopicoDTO(ProgressoTopico progressao) {
        // First check if progressao is null
        if (progressao == null) {
            ProgressoTopicoResponseDTO.ProgressoTopicoResponseDTOBuilder builder =
                    ProgressoTopicoResponseDTO.builder()
                            .status(StatusTopico.TOPICO_NAO_INICIADO);
            return builder.build();
        }

        // Now we know progressao is not null
        ProgressoTopicoResponseDTO.ProgressoTopicoResponseDTOBuilder builder =
                ProgressoTopicoResponseDTO.builder()
                        .id(progressao.getId())
                        .topicoId(progressao.getTopico().getId())
                        .topicoNome(progressao.getTopico().getNome())
                        .ordem(progressao.getTopico().getOrdem())
                        .status(progressao.getStatus())
                        .dataInicio(progressao.getDataInicio())
                        .dataConclusao(progressao.getDataConclusao())
                        .concluido(progressao.isConcluido())
                        .progresso(progressao.getProgresso())
                        .ativo(progressao.getAtivo());


        return builder.build();
    }

    // vamos atrualizar

    public ProgressoDetalhadoResponseDTO toProgressoDetalhadoDTO(List<ProgressoAluno> progressos) {
        if (progressos == null || progressos.isEmpty()) {
            return null;
        }

        ProgressoDetalhadoResponseDTO.ProgressoDetalhadoResponseDTOBuilder builder =
                ProgressoDetalhadoResponseDTO.builder()
                        .alunoId(progressos.get(0).getAluno().getId())
                        .alunoNome(progressos.get(0).getAluno().getNome());

        List<ProgressoDetalhadoResponseDTO.ProgressoInstrumentoDTO> instrumentosDTO = progressos.stream()
                .map(this::toInstrumentoProgressoDTO)
                .toList();

        builder.instrumentos(instrumentosDTO);
        return builder.build();
    }

    private ProgressoDetalhadoResponseDTO.ProgressoInstrumentoDTO toInstrumentoProgressoDTO(ProgressoAluno progresso) {
        return ProgressoDetalhadoResponseDTO.ProgressoInstrumentoDTO.builder()
                .instrumentoId(progresso.getInstrumento().getId())
                .instrumentoNome(progresso.getInstrumento().getNome())
                .progressoGeral(progresso.getProgressoGeral())
                .disciplinas(toProgressoDisciplinasDTO(progresso.getDisciplinas()))
                .build();
    }

    public List<ProgressoDetalhadoResponseDTO.ProgressoDisciplinaDTO> toProgressoDisciplinasDTO(List<ProgressoDisciplina> disciplinas) {
        return disciplinas.stream()
                .map(this::toProgressoDisciplinaDTO)
                .toList();
    }


    public ProgressoDetalhadoResponseDTO.ProgressoDisciplinaDTO toProgressoDisciplinaDTO(ProgressoDisciplina disciplina) {
        return ProgressoDetalhadoResponseDTO.ProgressoDisciplinaDTO.builder()
                .disciplinaId(disciplina.getDisciplina().getId())
                .disciplinaNome(disciplina.getDisciplina().getNome())
                .progresso(disciplina.getProgresso())
                .concluida(disciplina.isConcluido())
                .topicos(toProgressoTopicosDTO(disciplina.getTopicos()))
                .build();
    }

    private List<ProgressoDetalhadoResponseDTO.ProgressoTopicoDTO> toProgressoTopicosDTO(List<ProgressoTopico> topicos) {
        return topicos.stream()
                .map(this::toTopicoProgressoDTO)
                .toList();
    }

    private ProgressoDetalhadoResponseDTO.ProgressoTopicoDTO toTopicoProgressoDTO(ProgressoTopico topico) {
        return ProgressoDetalhadoResponseDTO.ProgressoTopicoDTO.builder()
                .topicoId(topico.getTopico().getId())
                .topicoNome(topico.getTopico().getNome())
                .concluido(topico.isConcluido())
                .dataConclusao(topico.getDataConclusao())
                .observacoes(topico.getObservacoes())
                .build();
    }


}


