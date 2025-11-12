package com.alangodoy.studioApp.business.escola.converter.progresso;


import com.alangodoy.studioApp.business.escola.dto.out.progresso.ProgressoAlunoResumoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusProgresso;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProgressoAlunoResumoConverter {

    public ProgressoAlunoResumoResponseDTO toProgressoAlunoResumoDTO(ProgressoAluno entity) {
        if (entity == null) {
            return null;
        }

        ProgressoAlunoResumoResponseDTO dto = new ProgressoAlunoResumoResponseDTO();
        dto.setId(entity.getId());

        // Mapeamento do Instrumento
        if (entity.getInstrumento() != null) {
            dto.setInstrumentoId(entity.getInstrumento().getId());
            dto.setInstrumentoNome(entity.getInstrumento().getNome());
        }

        // Mapeamento dos campos de progresso
        dto.setStatus(entity.getStatus());
        dto.setProgressoGeral(entity.getProgressoGeral());
        dto.setUltimaAtualizacao(entity.getUltimaAtualizacao());
        dto.setDataInicio(entity.getDataInicio());

        // Calcula resumo das disciplinas
        if (entity.getDisciplinas() != null) {
            dto.setTotalDisciplinas(entity.getDisciplinas().size());
            dto.setDisciplinasConcluidas((int) entity.getDisciplinas().stream()
                    .filter(d -> d.getStatus() == StatusProgresso.DISCIPLINA_CONCLUIDA)
                    .count());
        }

        return dto;
    }

    public List<ProgressoAlunoResumoResponseDTO> toDTOList(List<ProgressoAluno> entities) {
        return entities.stream()
                .map(this::toProgressoAlunoResumoDTO)
                .toList();
    }
}
