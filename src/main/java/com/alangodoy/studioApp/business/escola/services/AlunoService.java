package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.aluno.AlunoConverter;
import com.alangodoy.studioApp.business.escola.converter.aluno.AulaConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoInstrumentoMatriculaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AlunoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AulaResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusAula;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.DadosInvalidosException;
import com.alangodoy.studioApp.infrastructure.exception.HorarioIndisponivelException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.*;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.Mensalidade;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlunoService {

    private final AulaRepository aulaRepository;
    private final AulaConverter aulaConverter;
    private final MatriculaService matriculaService;
    private final AlunoRepository alunoRepository;
    private final ProgressoAlunoRepository progressoAlunoRepository;
    private final AlunoConverter alunoConverter;
    private final MensalidadeRepository mensalidadeRepository;
    private final AlunoInstrumentoRepository alunoInstrumentoRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final ProgressoService progressoService;
    private final ProfessorRepository professorRepository;
    private final ProfessorService professorService;
    private final ObjectMapper jacksonConfig;

    @Transactional
    public AlunoResponseDTO cadastrarAluno(@Valid AlunoRequestDTO alunoDTO) {


        validarDados(alunoDTO);

        Aluno aluno = alunoConverter.toEntity(alunoDTO);

        Aluno alunoSalvo = alunoRepository.save(aluno);

        Mensalidade mensalidade = criarMensalidade(alunoSalvo, alunoDTO.getValorMensalidade(), alunoDTO.getVencimentoMensalidade(), false);
        atualizarAlunoComMensalidade(alunoSalvo, mensalidade);


        return alunoConverter.toDTO(alunoSalvo);
    }

    @Transactional
    public void deletarAluno(Long id) {

        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        // 1️⃣ Inativar aluno
        aluno.setAtivo(false);

        // 2️⃣ Cancelar aulas futuras de TODAS as matrículas
        for (AlunoInstrumento matricula : aluno.getInstrumentosAluno()) {
            aulaRepository.deleteFutureAulasByAlunoInstrumento(
                    matricula, LocalDateTime.now()
            );
        }

        // 3️⃣ Tratar mensalidades em aberto (regra de negócio sua)
        aluno.getMensalidades().removeIf(
                m -> m.getStatus() == StatusMensalidade.ABERTA
        );

        // 4️⃣ Ajustar contadores dos instrumentos
        for (AlunoInstrumento matricula : aluno.getInstrumentosAluno()) {
            Instrumento instrumento = matricula.getInstrumento();
            instrumento.decrementarQuantidadeAlunos();
            instrumentoRepository.save(instrumento);
        }

        // 5️⃣ Salvar estado final
        alunoRepository.save(aluno);
    }


    public AlunoResponseDTO buscarPorId(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com ID: " + id));
        return alunoConverter.toDTO(aluno);

    }


    public void matricularAluno(AlunoInstrumentoMatriculaRequestDTO dto) {

        Aluno aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        Instrumento instrumento = buscarEAtualizarInstrumento(dto.getInstrumentoId());

        boolean existe = alunoInstrumentoRepository.existsByAlunoIdAndInstrumentoId(aluno.getId(), instrumento.getId());

        if (!existe) {

            Professor professor = professorService.encontrarProfessorParaInstrumento(instrumento.getId(), dto.getProfessorId());

            validarDisponibilidadeProfessor(professor, dto.getDiaSemanaAula(), dto.getHorarioAula());

            validarHorarioDisponivel(professor, dto.getDiaSemanaAula(), dto.getHorarioAula());
log.info("dataMatricula: " + dto.getDataMatricula());
            LocalDate dataMatricula = dto.getDataMatricula() != null ? dto.getDataMatricula() : LocalDate.now();

            AlunoInstrumento matricula = AlunoInstrumento.builder()
                    .aluno(aluno)
                    .instrumento(instrumento)
                    .professor(professor)
                    .dataMatricula(dataMatricula)
                    .diaSemanaAula(dto.getDiaSemanaAula())
                    .horarioAula(dto.getHorarioAula())
                    .build();


            aluno.getInstrumentosAluno().add(matricula);
            AlunoInstrumento matriculaSalva = alunoInstrumentoRepository.save(matricula);

            Long number = alunoInstrumentoRepository.proximoNumeroPorData(matriculaSalva.getDataMatricula());

            matricula.setNumeroMatricula(number);

            alunoInstrumentoRepository.save(matricula);
            // Cria a aula inicial marcando como recorrente
            criarRecorrenciaDeAulas(matricula);

            progressoService.iniciarProgressaoPorMatricula(matricula.getId());
        } else {
            throw new ConflitException("ja existe um matricula neste Instrumento");
        }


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

    public List<AlunoResponseDTO> listarTodosMesmo() {
        return alunoRepository.findAll()
                .stream()
                .map(alunoConverter::toDTO)  // Usando o construtor especial
                .toList();
    }


    @Transactional
    public AlunoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {

        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        validarNomeUnico(aluno, updates);

        Map<String, Object> campos = new HashMap<>(updates);

        // Mensalidade geral (se fizer parte do modelo)
        BigDecimal valorMensalidade = extrairValorMensalidade(campos);
        Integer vencimentoMensalidade = extrairVencimentoMensalidade(campos);

        // 1️⃣ Ativar / inativar aluno
        boolean reativado = tratarReativacao(aluno, campos);

        // 2️⃣ Atualizar dados pessoais
        aplicarCamposSimples(aluno, campos);

        // 3️⃣ Atualizar matrículas (lista de DTOs)
        if (updates.containsKey("instrumentos")) {

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> lista = (List<Map<String, Object>>) updates.get("instrumentos");

            for (Map<String, Object> map : lista) {

                AlunoInstrumentoMatriculaRequestDTO dto =
                        jacksonConfig.convertValue(map, AlunoInstrumentoMatriculaRequestDTO.class);
                matriculaService.atualizarOuCriarMatricula(aluno, dto);
            }
        }

        Aluno alunoSalvo = alunoRepository.save(aluno);


        Mensalidade mensalidade = criarMensalidade(
                alunoSalvo,
                valorMensalidade,
                vencimentoMensalidade,
                true

        );
        atualizarAlunoComMensalidade(alunoSalvo, mensalidade);

        // 4️⃣ Reativação — somente cria mensalidade, não aulas
        if (reativado) {


            Mensalidade mensalidadere = criarMensalidade(
                    alunoSalvo,
                    valorMensalidade,
                    vencimentoMensalidade,
                    false

            );
            atualizarAlunoComMensalidade(alunoSalvo, mensalidadere);
        }

        return alunoConverter.toDTO(alunoSalvo);
    }


//=====================================
//    Metodos privados utilitarios
//=====================================

    private void validarNomeUnico(Aluno aluno, Map<String, Object> updates) {
        if (updates.containsKey("nome")) {
            String novoNome = String.valueOf(updates.get("nome"));
            if (!aluno.getNome().equals(novoNome) && alunoRepository.existsByNome(novoNome)) {
                throw new ConflitException("Já existe um aluno com este nome");
            }
        }
    }

    private BigDecimal extrairValorMensalidade(Map<String, Object> updates) {
        if (!updates.containsKey("valorMensalidade")) {
            return null;
        }
        return new BigDecimal(String.valueOf(updates.get("valorMensalidade")));
    }

    private Integer extrairVencimentoMensalidade(Map<String, Object> updates) {
        if (!updates.containsKey("vencimentoMensalidade")) {
            return null;
        }
        return Integer.parseInt(String.valueOf(updates.get("vencimentoMensalidade")));
    }

    private boolean tratarReativacao(Aluno aluno, Map<String, Object> campos) {
        if (!campos.containsKey("ativo")) {
            return false;
        }

        boolean valorNovo = Boolean.parseBoolean(String.valueOf(campos.get("ativo")));
        boolean estavaInativo = !aluno.isAtivo();

        aluno.setAtivo(valorNovo);
        campos.remove("ativo");

        return estavaInativo && valorNovo;
    }


    private void aplicarCamposSimples(Aluno aluno, Map<String, Object> campos) {
        for (Map.Entry<String, Object> entry : campos.entrySet()) {
            String campo = entry.getKey();
            Object valor = entry.getValue();

            if (valor == null) {
                continue;
            }

            switch (campo) {
                case "nome":
                    aluno.setNome(String.valueOf(valor));
                    break;

                case "email":
                    aluno.setEmail(String.valueOf(valor));
                    break;

                case "telefone":
                    aluno.setTelefone(String.valueOf(valor));
                    break;

                case "telefoneResponsavel":
                    aluno.setTelefoneResponsavel(String.valueOf(valor));
                    break;

                default:
                    break;
            }
        }
    }


    private void validarHorarioDisponivel(Professor professor, DayOfWeek dia, LocalTime hora) {
        boolean ocupado = aulaRepository.existsByProfessorAndDiaSemanaAulaAndHorarioAula(professor, dia, hora);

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


    private Mensalidade criarMensalidade(Aluno aluno, BigDecimal valor, Integer vencimento, boolean edit) {

        LocalDateTime dataHora = LocalDateTime.now();

        if (edit) {
            List<Mensalidade> mensalidade = mensalidadeRepository.findAll();
            inativarMensalidades(dataHora, mensalidade);
        }

        Mensalidade mensalidade = new Mensalidade();
        mensalidade.setValor(valor);
        mensalidade.setStatus(StatusMensalidade.ABERTA);
        mensalidade.setDataVencimento(
                LocalDate
                        .now()
                        .withDayOfMonth(
                                vencimento != null ? vencimento : 10
                        ));
        mensalidade.setAluno(aluno);
        mensalidade.setDataUltimaAtualizacao(dataHora);
        mensalidade.setAno(LocalDate.now().getYear());
        return mensalidadeRepository.save(mensalidade);
    }

    private void atualizarAlunoComMensalidade(Aluno aluno, Mensalidade mensalidade) {
        if (!aluno.isAtivo()) {
            throw new DadosInvalidosException("Aluno Inativo!");
        }
        if (aluno.getMensalidades() == null) {
            aluno.setMensalidades(new HashSet<>());
        }
        mensalidade.setAluno(aluno);  // Importante para manter o lado proprietário da relação
        aluno.getMensalidades().add(mensalidade);
        alunoRepository.save(aluno);
    }

    private void inativarMensalidades(LocalDateTime dataHora, List<Mensalidade> mensalidadesParaInativar) {
        mensalidadesParaInativar.stream()
                .filter(m -> Objects.nonNull(m.getDataUltimaAtualizacao()))
                .filter(m -> m.getDataUltimaAtualizacao().isBefore(dataHora))
                .forEach(m -> m.setAtivo(false));

    }


    private void validarDisponibilidadeProfessor(Professor professor, DayOfWeek diaSemana, LocalTime horario) {
        // Verifica se o professor já tem aula no mesmo horário
        boolean horarioOcupado = aulaRepository.existsByProfessorAndDiaSemanaAulaAndHorarioAula(
                professor,
                diaSemana,
                horario
        );

        if (horarioOcupado) {
            throw new ConflitException("O professor já tem aula agendada neste dia e horário");
        }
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
                Aula aula = Aula.builder()
                        .aluno(aluno)
                        .professor(professor)
                        .alunoInstrumento(matricula)
                        .dataHora(dataHoraAula)
                        .horarioAula(horarioAula)
                        .diaSemanaAula(diaSemana)
                        .horarioPadrao(horarioAula)
                        .observacoes("Aula inicial do plano de ensino")
                        .recorrente(true)
                        .status(StatusAula.AGENDADA)
                        .build();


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
                Aula aulaGet = ultimaAula.get();
                LocalDate dataUltimaAula = aulaGet.getDataHora().toLocalDate();
                LocalDate dataFinal = dataUltimaAula.plusMonths(3); // Gera mais 3 meses
                LocalTime horarioAula = aulaGet.getHorarioAula();
                DayOfWeek diaSemana = aulaGet.getDiaSemanaAula();

                AlunoInstrumento matricula = aulaGet.getAlunoInstrumento();
                Professor professor = matricula.getProfessor();


                // Gera aulas semanais até a dataFinal
                for (LocalDate data = dataUltimaAula.plusWeeks(1); !data.isAfter(dataFinal); data = data.plusWeeks(1)) {
                    LocalDateTime novaDataHora = LocalDateTime.of(data, aulaGet.getHorarioAula());

                    if (!aulaRepository.existsByAlunoInstrumentoAndDataHoraAfter(matricula, novaDataHora)) {
                        Aula aula = Aula.builder()
                                .aluno(aluno)
                                .professor(professor)
                                .alunoInstrumento(matricula)
                                .dataHora(novaDataHora)
                                .horarioAula(horarioAula)
                                .diaSemanaAula(diaSemana)
                                .horarioPadrao(horarioAula)
                                .observacoes("Aula inicial do plano de ensino")
                                .recorrente(true)
                                .status(StatusAula.AGENDADA)
                                .build();


                        aulaRepository.save(aula);
                    }
                }
            }
        }

    }


}







