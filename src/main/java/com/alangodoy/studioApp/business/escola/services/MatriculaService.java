package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoRequestDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusAula;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.*;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MatriculaService {

    private final AlunoInstrumentoRepository alunoRepository;
    private final ProgressoAlunoRepository progressoAlunoRepository;
    private final ProfessorRepository professorRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final AulaRepository aulaRepository;
    private final ProgressoService progressoService;
log
    /**
     * Atualiza OU cria uma matrícula (AlunoInstrumento) dependendo se o DTO tem matriculaId.
     */
    public AlunoInstrumento atualizarOuCriarMatricula(Aluno aluno, AlunoInstrumentoMatriculaRequestDTO dto) {

        AlunoInstrumento matricula;

        // 1️⃣ Se vier matriculaId → atualizar matrícula existente
        if (dto.getId() != null) {
            matricula = aluno.getInstrumentosAluno().stream()
                    .filter(m -> dto.getId().equals(m.getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada para este aluno"));
        }
        // 2️⃣ Se NAO vier matriculaId → criar nova matrícula
        else {
            matricula = new AlunoInstrumento();
            matricula.setAluno(aluno);
            aluno.getInstrumentosAluno().add(matricula);
        }

        // 3️⃣ Atualiza instrumento
        if (dto.getInstrumentoId() != null) {
            Instrumento instrumento = instrumentoRepository.findById(dto.getInstrumentoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
            matricula.setInstrumento(instrumento);
        }

        // 4️⃣ Atualiza professor
        if (dto.getProfessorId() != null) {
            Professor professor = professorRepository.findById(dto.getProfessorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Professor não encontrado"));
            matricula.setProfessor(professor);

            // Atualiza professor nas aulas FUTURAS
            aulaRepository.findByAlunoInstrumentoAndDataHoraAfter(
                    matricula, LocalDateTime.now()
            ).forEach(a -> a.setProfessor(professor));
        }

        boolean alterouHorario = false;

        // 5️⃣ Atualiza dia da semana
        if (dto.getDiaSemanaAula() != null) {
            matricula.setDiaSemanaAula(dto.getDiaSemanaAula());
            alterouHorario = true;
        }

        // 6️⃣ Atualiza horário
        if (dto.getHorarioAula() != null) {
            matricula.setHorarioAula(dto.getHorarioAula());
            alterouHorario = true;
        }

        // 7️⃣ Se horário/dia mudou → remover aulas futuras e recriar recorrência
        if (alterouHorario) {
            aulaRepository.deleteFutureAulasByAlunoInstrumento(matricula, LocalDateTime.now());
            criarRecorrenciaDeAulas(matricula);
        }

        // 8️⃣ Criar progresso se ainda não existir
        if (matricula.getId() == null ||
                !progressoAlunoRepository.existsByAlunoIdAndInstrumentoId(matricula.getAluno().getId(), matricula.getInstrumento().getId())) {
            alunoRepository.save(matricula);
            progressoService.iniciarProgressaoPorMatricula(matricula.getId());
        }

        // 9️⃣ Salvar matrícula via repositório
        return alunoRepository.save(matricula);
    }

    public void deletarMatricula(Long id){
        AlunoInstrumento matricula = alunoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Matricula nao encontrada"));
        Instrumento instrumento = matricula.getInstrumento();
        instrumento.decrementarQuantidadeAlunos();
        alunoRepository.delete(matricula);
    }

    private void criarRecorrenciaDeAulas(AlunoInstrumento matricula) {

        Aluno aluno = matricula.getAluno();
        Professor professor = matricula.getProfessor();
        DayOfWeek diaSemana = matricula.getDiaSemanaAula();
        LocalTime horarioAula = matricula.getHorarioAula();

        LocalDate hoje = LocalDate.now();
        LocalDate dataInicial = hoje.with(TemporalAdjusters.nextOrSame(diaSemana));
        LocalDate dataFinal = dataInicial.plusMonths(3); // Gera aulas para 3 meses

        for (LocalDate data = dataInicial; !data.isAfter(dataFinal); data = data.plusWeeks(1)) {
            LocalDateTime dataHoraAula = LocalDateTime.of(data, horarioAula);
            // ideal: ter existsByAlunoInstrumentoAndDataHora
            if (!aulaRepository.existsByAlunoInstrumentoAndDataHoraAfter(matricula, dataHoraAula)) {
                Aula aula = new Aula();
                aula.setAluno(aluno);
                aula.setProfessor(professor);
                aula.setDataHora(dataHoraAula);
                aula.setDiaSemanaAula(diaSemana);
                aula.setHorarioPadrao(horarioAula);
                aula.setHorarioAula(horarioAula);
                aula.setObservacoes("Aula inicial do plano de ensino");
                aula.setRecorrente(true);
                aula.setStatus(StatusAula.AGENDADA);

                aulaRepository.save(aula);
            }

        }
    }
}