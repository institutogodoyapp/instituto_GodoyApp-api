package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.aluno.AlunoConverter;
import com.alangodoy.studioApp.business.escola.converter.aluno.AulaConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AlunoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AulaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusAula;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.HorarioIndisponivelException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aula;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.Mensalidade;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlunoService {

    private final AulaRepository aulaRepository;
    private final AulaConverter aulaConverter;
    private final AlunoRepository alunoRepository;
    private final AlunoConverter alunoConverter;
    private final ProgressoAlunoRepository progressoAlunoRepository;
    private final MensalidadeRepository mensalidadeRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final ProfessorRepository professorRepository;
    private final ProgressoService progressoService;
    private final ProfessorService professorService;

    @Transactional
    public AlunoResponseDTO cadastrarAluno(@Valid AlunoRequestDTO alunoDTO) {

        log.info("Iniciando aluno{}", alunoDTO.getProfessorId());
        validarDados(alunoDTO);
        validarHorarioDisponivel(alunoDTO);

        Instrumento instrumento = buscarEAtualizarInstrumento(alunoDTO.getInstrumentoId());

        Professor professor = professorService.encontrarProfessorParaInstrumento(instrumento.getId(), alunoDTO.getProfessorId());

        // Verifica conflito de horário com o professor
        validarDisponibilidadeProfessor(professor, alunoDTO.getDiaSemanaAula(), alunoDTO.getHorarioAula());

        Aluno alunoSalvo = salvarAluno(alunoDTO, instrumento, professor);

        // Cria a aula inicial marcando como recorrente
        criarRecorrenciaDeAulas(alunoSalvo, professor, alunoDTO.getDiaSemanaAula(), alunoDTO.getHorarioAula());

        Mensalidade mensalidade = criarMensalidade(alunoSalvo);


        atualizarAlunoComMensalidade(alunoSalvo, mensalidade);
        progressoService.iniciarProgressao(alunoSalvo.getId(), instrumento.getId());

        return alunoConverter.toDTO(alunoSalvo);
    }

    @Transactional
    public void deletarAluno(Long id) {
        Instrumento instrumento = new Instrumento();

        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        aluno.setAtivo(false);

        instrumento.decrementarQuantidadeAlunos();

        alunoRepository.save(aluno);
    }


    public AlunoResponseDTO buscarPorId(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com ID: " + id));
        return alunoConverter.toDTO(aluno);

    }

    public List<AulaResponseDTO> listarAulasPorAluno(Long alunoId) {
        // Verifica se o aluno existe
        if (!alunoRepository.existsById(alunoId)) {
            throw new ResourceNotFoundException("Aluno não encontrado com ID: " + alunoId);
        }

        // Busca as aulas no repositório
        List<Aula> aulas = aulaRepository.findByAlunoIdOrderByDataHoraAsc(alunoId);


        // Converte para DTO usando o converter específico
        return aulaConverter.toDTOList(aulas);
    }


    public List<AlunoResponseDTO> listarTodos() {
        return alunoRepository.findByAtivoTrue()
                .stream()
                .map(alunoConverter::toDTO)  // Usando o construtor especial
                .toList();
    }


    @Transactional
    public AlunoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("aluno não encontrada"));
        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!aluno.getNome().equals(novoNome) && alunoRepository.existsByNome(novoNome)) {
                throw new ConflitException("Já existe uma aluno com este nome");
            }
        }

        String instrumentoKey = "instrumentoId";
        // Tratamento especial para instrumentoId
        if (updates.containsKey(instrumentoKey)) {
            Long instrumentoId = Long.valueOf(updates.get(instrumentoKey).toString());
            Instrumento instrumento = instrumentoRepository.findById(instrumentoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
            aluno.setInstrumento(instrumento);
            updates.remove(instrumentoKey); // Remove para não tentar atualizar via reflection
        }
        String diaSemanaKey = "diaSemanaAula";
        String horarioKey = "horarioAula";
        // Tratamento especial para diaSemanaAula e horarioAula - aplica a TODAS as aulas
        if ((updates.containsKey(diaSemanaKey) || updates.containsKey(horarioKey))
                && !aluno.getAulas().isEmpty()) {

            DayOfWeek novoDia = updates.containsKey(diaSemanaKey)
                    ? DayOfWeek.valueOf(updates.get(diaSemanaKey).toString())
                    : null;

            LocalTime novoHorario = updates.containsKey(horarioKey)
                    ? LocalTime.parse(updates.get(horarioKey).toString())
                    : null;

            // Atualiza todas as aulas do aluno
            for (Aula aula : aluno.getAulas()) {
                if (novoDia != null) {
                    aula.setDiaSemanaAula(novoDia);
                }
                if (novoHorario != null) {
                    aula.setHorarioAula(novoHorario);
                }
            }

            updates.remove(diaSemanaKey);
            updates.remove(horarioKey);
        }
        try {
            EntityUpdate.updatePartialEntity(aluno, updates);
            return alunoConverter.toDTO(alunoRepository.save(aluno));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar aluno: " + e.getMessage());
        }
    }


    private void validarHorarioDisponivel(AlunoRequestDTO alunoDTO) {
        Aluno aluno = alunoConverter.toEntity(alunoDTO);
        log.info("Validando aluno: {}", aluno.getNome());
        boolean ocupado = aulaRepository.existsByProfessorAndDiaSemanaAulaAndHorarioAula(aluno.getProfessor(),alunoDTO.getDiaSemanaAula(), alunoDTO.getHorarioAula());

        if (ocupado) {
            throw new HorarioIndisponivelException("Horário já ocupado por outro aluno");
        }
    }

    private void validarDados(AlunoRequestDTO alunoDTO) {

        if (alunoRepository.existsByCpf(alunoDTO.getCpf())) {
            throw new ConflitException("O CPF informado já está em uso.");
        }

        if (alunoRepository.existsByNome(alunoDTO.getNome())) {
            throw new ConflitException("O nome informado já está em uso.");
        }

    }


    private Instrumento buscarEAtualizarInstrumento(Long instrumentoId) {
        Instrumento instrumento = instrumentoRepository.findByIdAndAtivoTrue(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
        instrumento.incrementarQuantidadeAlunos();
        return instrumentoRepository.save(instrumento);
    }

    private Aluno salvarAluno(AlunoRequestDTO dto, Instrumento instrumento, Professor professor) {
        Aluno aluno = alunoConverter.toEntity(dto);
        aluno.setProfessor(professor);
        aluno.setInstrumento(instrumento);
        aluno.setNome(dto.getNome());
        aluno.setCpf(dto.getCpf());
        aluno.setEmail(dto.getEmail());
        aluno.setTelefone(dto.getTelefone());

        return alunoRepository.save(aluno);
    }

    private Mensalidade criarMensalidade(Aluno aluno) {
        Mensalidade mensalidade = new Mensalidade();
        mensalidade.setValor(new BigDecimal("300.00"));
        mensalidade.setStatus(StatusMensalidade.ABERTA);
        mensalidade.setDataVencimento(LocalDate.now().withDayOfMonth(10)); // padrão: dia 10 do mês atual
        mensalidade.setAluno(aluno);
        mensalidade.setAno(LocalDate.now().getYear());
        return mensalidadeRepository.save(mensalidade);
    }

    private void atualizarAlunoComMensalidade(Aluno aluno, Mensalidade mensalidade) {
        if (aluno.getMensalidades() == null) {
            aluno.setMensalidades(new HashSet<>());
        }
        mensalidade.setAluno(aluno);  // Importante para manter o lado proprietário da relação
        aluno.getMensalidades().add(mensalidade);
        alunoRepository.save(aluno);
    }


    private void validarDisponibilidadeProfessor(Professor professor, DayOfWeek diaSemana, LocalTime horario) {
        // Verifica se o professor já tem aula no mesmo horário
        log.info("professor: " + professor.getNome());
        boolean horarioOcupado = aulaRepository.existsByProfessorAndDiaSemanaAulaAndHorarioAula(
                professor,
                diaSemana,
                horario
        );

        if (horarioOcupado) {
            throw new ConflitException("O professor já tem aula agendada neste dia e horário");
        }
    }


    private void criarRecorrenciaDeAulas(Aluno aluno, Professor professor, DayOfWeek diaSemana, LocalTime horarioAula) {

        LocalDate hoje = LocalDate.now();
        LocalDate dataInicial = hoje.with(TemporalAdjusters.nextOrSame(diaSemana));
        LocalDate dataFinal = dataInicial.plusMonths(3); // Gera aulas para 3 meses

        for (LocalDate data = dataInicial; !data.isAfter(dataFinal); data = data.plusWeeks(1)) {
            LocalDateTime dataHoraAula = LocalDateTime.of(data, horarioAula);

            // Verifica se já não existe uma aula nesse horário (evitar duplicação)
            if (!aulaRepository.existsByAlunoAndProfessorAndDataHora(aluno, professor, dataHoraAula)) {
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

    @Scheduled(cron = "0 0 2 1 * ?")
    @Transactional
    public void gerarProximasAulasRecorrentes() {
        // Busca alunos com aulas recorrentes que têm aulas futuras
        List<Aluno> alunosComAulasRecorrentes = alunoRepository.findByAulasRecorrenteTrueAndAtivoTrue();

        for (Aluno aluno : alunosComAulasRecorrentes) {
            // Pega a última aula agendada do aluno
            Optional<Aula> ultimaAula = aulaRepository.findTopByAlunoOrderByDataHoraDesc(aluno);

            if (ultimaAula.isPresent()) {
                Aula aula = ultimaAula.get();
                LocalDate dataUltimaAula = aula.getDataHora().toLocalDate();
                LocalDate dataFinal = dataUltimaAula.plusMonths(3); // Gera mais 3 meses

                // Gera aulas semanais até a dataFinal
                for (LocalDate data = dataUltimaAula.plusWeeks(1); !data.isAfter(dataFinal); data = data.plusWeeks(1)) {
                    LocalDateTime novaDataHora = LocalDateTime.of(data, aula.getHorarioAula());

                    if (!aulaRepository.existsByAlunoAndProfessorAndDataHora(aluno, aula.getProfessor(), novaDataHora)) {
                        Aula novaAula = new Aula();
                        novaAula.setAluno(aluno);
                        novaAula.setProfessor(aula.getProfessor());
                        novaAula.setDataHora(novaDataHora);
                        novaAula.setDiaSemanaAula(aula.getDiaSemanaAula());
                        novaAula.setHorarioPadrao(aula.getHorarioAula());
                        novaAula.setRecorrente(true);
                        novaAula.setStatus(StatusAula.AGENDADA);

                        aulaRepository.save(novaAula);
                    }
                }
            }
        }
    }


}







