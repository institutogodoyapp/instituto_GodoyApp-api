package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.aluno.RelatorioAulaConverter;
import com.alangodoy.studioApp.business.escola.dto.in.RelatorioAulaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.RelatorioAulaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.RelatorioAula;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.AlunoRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.ProfessorRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.RelatorioAulaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RelatorioAulaService {


    private final RelatorioAulaRepository relatorioAulaRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final RelatorioAulaConverter relatorioAulaConverter;


    public RelatorioAulaResponseDTO criarRelatorio(RelatorioAulaRequestDTO dto) {

        Professor professor = professorRepository.findById(dto.getProfessorId())
                .orElseThrow(() -> new ResourceNotFoundException("Professor não encontrado"));

        RelatorioAula relatorio = new RelatorioAula();
        relatorio.setDataAula(dto.getDataAula());
        relatorio.setProfessor(professor);
        relatorio.setDescricao(dto.getDescricao());

        if (dto.getAlunoId() != null) {
            Aluno aluno = alunoRepository.findById(dto.getAlunoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));
            relatorio.setAluno(aluno);
        }


        RelatorioAula saved = relatorioAulaRepository.save(relatorio);
        return relatorioAulaConverter.toDTO(saved);
    }

    public List<RelatorioAulaResponseDTO> listarPorAlunoId(Long alunoId) {
        List<RelatorioAula> relatorios;
        relatorios = relatorioAulaRepository.findByAlunoId(alunoId);

        return relatorios.stream()
                .map(relatorioAulaConverter::toDTO)
                .toList();
    }


    public List<RelatorioAulaResponseDTO> listarRelatorios(
            Long professorId, Long alunoId, LocalDate dataInicio, LocalDate dataFim) {

        List<RelatorioAula> relatorios;

        if (professorId != null && dataInicio != null && dataFim != null) {
            relatorios = relatorioAulaRepository.findRelatoriosPorProfessorEPeriodo(professorId, dataInicio, dataFim);
        } else if (professorId != null) {
            relatorios = relatorioAulaRepository.findByProfessorId(professorId);
        } else if (alunoId != null) {
            relatorios = relatorioAulaRepository.findByAlunoId(alunoId);
        } else if (dataInicio != null && dataFim != null) {
            relatorios = relatorioAulaRepository.findByDataAulaBetween(dataInicio, dataFim);
        } else {
            relatorios = relatorioAulaRepository.findAll();
        }

        return relatorios.stream()
                .map(relatorioAulaConverter::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RelatorioAulaResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        RelatorioAula categoria = relatorioAulaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        try {
            EntityUpdate.updatePartialEntity(categoria, updates);
            return relatorioAulaConverter.toDTO(relatorioAulaRepository.save(categoria));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }



}
