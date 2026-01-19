package com.alangodoy.studioApp.business.escola.converter.aluno;

import com.alangodoy.studioApp.business.escola.converter.instrumento.InstrumentoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AulaResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aula;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AlunoInstrumentoConverter {

    private final InstrumentoConverter  instrumentoConverter;
    private final ProfessorConverter professorConverter;

    public AlunoInstrumentoMatriculaRequestDTO toDTO(AlunoInstrumento entity) {
        return AlunoInstrumentoMatriculaRequestDTO.builder()
                .id(entity.getId())
                .diaSemanaAula(entity.getDiaSemanaAula())
                .horarioAula(entity.getHorarioAula())
                .instrumento(instrumentoConverter.toInstrumentoDTO(entity.getInstrumento()))
                .professor(professorConverter.toDTO(entity.getProfessor()))
                .numeroMatricula(entity.getNumeroMatricula())
                .dataMatricula(entity.getDataMatricula())
                .instrumentoId(entity.getInstrumento().getId())
                .professorId(entity.getProfessor().getId())
                .alunoId(entity.getAluno().getId())
                .build();
    }

    public List<AlunoInstrumentoMatriculaRequestDTO> toDTOList(List<AlunoInstrumento> matricula) {
        return matricula.stream()
                .map(this::toDTO)
                .toList();
    }

}
