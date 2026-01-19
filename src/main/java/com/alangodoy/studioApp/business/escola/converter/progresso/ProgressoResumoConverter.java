package com.alangodoy.studioApp.business.escola.converter.progresso;


import com.alangodoy.studioApp.business.escola.dto.out.progresso.ProgressoResumoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusProgresso;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusTopico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProgressoResumoConverter {


    public ProgressoResumoResponseDTO toDTO(List<ProgressoAluno> progressoes) {
        if (progressoes == null || progressoes.isEmpty()) {
            return null;
        }

        // Calcula totais consolidados
        long totalDisciplinas = progressoes.stream()
                .mapToLong(p -> p.getDisciplinas().size())
                .sum();

        long disciplinasConcluidas = progressoes.stream()
                .flatMap(p -> p.getDisciplinas().stream())
                .filter(d -> d.getStatus() == StatusProgresso.DISCIPLINA_CONCLUIDA)
                .count();

        long totalTopicos = progressoes.stream()
                .flatMap(p -> p.getDisciplinas().stream())
                .mapToLong(d -> d.getTopicos().size())
                .sum();

        long topicosConcluidos = progressoes.stream()
                .flatMap(p -> p.getDisciplinas().stream())
                .flatMap(d -> d.getTopicos().stream())
                .filter(t -> t.getStatus() == StatusTopico.TOPICO_CONCLUIDO)
                .count();

        Aluno aluno = progressoes.get(0).getAluno();

        ProgressoResumoResponseDTO.ProgressoResumoResponseDTOBuilder builder =
                ProgressoResumoResponseDTO.builder()
                        .alunoId(aluno.getId())
                        .alunoNome(aluno.getNome())
                        .totalDisciplinas(totalDisciplinas)
                        .disciplinasConcluidas(disciplinasConcluidas)
                        .totalTopicos(totalTopicos)
                        .topicosConcluidos(topicosConcluidos);


        // Calcula percentual geral
        if (totalDisciplinas > 0) {
            BigDecimal progresso = BigDecimal.valueOf(disciplinasConcluidas)
                    .divide(BigDecimal.valueOf(totalDisciplinas), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            builder.progressoGeral(progresso);
        } else {
            builder.progressoGeral(BigDecimal.ZERO);
        }

        return builder.build();
    }

}
