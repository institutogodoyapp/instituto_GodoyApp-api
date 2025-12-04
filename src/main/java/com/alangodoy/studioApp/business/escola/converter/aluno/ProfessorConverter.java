package com.alangodoy.studioApp.business.escola.converter.aluno;


import com.alangodoy.studioApp.business.escola.converter.instrumento.InstrumentoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.ProfessorRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AlunoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.ProfessorResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aula;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProfessorConverter {

    private final InstrumentoConverter instrumentoConverter;
    private final AulaConverter aulaConverter;
    private final MensalidadeConverter mensalidadeConverter;


    public Professor toEntity(ProfessorResponseDTO dto) {
        if (dto == null) return null;

        return Professor.builder()
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .ativo(dto.getAtivo())
                .statusEntity(dto.getStatusEntity())
                .build();
    }

    public Professor toEntityFromRequest(ProfessorRequestDTO dto) {
        if (dto == null) return null;

        return Professor.builder()
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .ativo(dto.getAtivo())
                .statusEntity(dto.getStatus())
                .build();
    }

    public ProfessorResponseDTO toDTO(Professor entity) {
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
                        .map(instrumentoConverter::toInstrumentoDTO) // transforma a entidade em DTO
                        .collect(Collectors.toSet())
        );
        dto.setInstrumentosIds(entity.getInstrumentos().stream()
                .map(Instrumento::getId)
                .collect(Collectors.toSet()));
        dto.setAlunos(entity.getAlunos().stream()
                .map(this::toAlunoDTO)
                .collect(Collectors.toSet()));


        return dto;
    }


    public List<ProfessorResponseDTO> toDTOList(List<Professor> professores) {
        return professores.stream()
                .map(this::toDTO)
                .toList();
    }


    public AlunoResponseDTO toAlunoDTO(Aluno entity) {
        if (entity == null) return null;

        AlunoResponseDTO dto = new AlunoResponseDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setCpf(entity.getCpf());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        dto.setDataCadastro(entity.getDataCadastro());
        dto.setStatusEntity(entity.getStatusEntity() == null ?  StatusSoft.CRIADO : entity.getStatusEntity());


        return dto;
    }

}