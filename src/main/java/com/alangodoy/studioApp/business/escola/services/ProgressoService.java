package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.progresso.ProgressoConverter;
import com.alangodoy.studioApp.business.escola.dto.out.progresso.*;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusProgresso;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusTopico;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.AlunoInstrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Disciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoDisciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoTopico;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgressoService {


    private final ProgressoAlunoRepository progressoAlunoRepository;
    private final ProgressoDisciplinaRepository progressoDisciplinaRepository;
    private final ProgressoTopicoRepository progressoTopicoRepository;
    private final AlunoRepository alunoRepository;
    private final AlunoInstrumentoRepository alunoInstRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final ProgressoConverter progressoConverter;


    // ========== MÉTODOS PRINCIPAIS ========== //

    /**
     * Inicia uma nova progressão para um aluno em um instrumento específico
     */
    @Transactional
    public ProgressoAlunoResponseDTO iniciarProgressao(Long alunoId, Long instrumentoId) {

        Aluno aluno = alunoRepository.findByIdAndAtivoTrue(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        Instrumento instrumento = instrumentoRepository.findWithConteudoCompletoByIdAndAtivoTrue(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));

        validarExistenciaProgressao(alunoId, instrumentoId);

        ProgressoAluno progressao = criarNovaProgressao(aluno, instrumento);
        ProgressoAluno salvo = progressoAlunoRepository.save(progressao);

        return progressoConverter.toProgressoAlunoDTO(salvo);
    }

    @Transactional
    public ProgressoAlunoResponseDTO iniciarProgressaoPorMatricula(Long alunoInstrumentoId) {
        // 1) Busca a matrícula
        AlunoInstrumento matricula = alunoInstRepository.findById(alunoInstrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("matricula não encontrada"));

        Long alunoId = matricula.getAluno().getId();
        Long instrumentoId = matricula.getInstrumento().getId();

        // 2) Garante que ainda não existe progresso pra essa matrícula
        validarExistenciaProgressao(alunoId, instrumentoId);
        // 3) Busca o instrumento com conteúdo pedagógico completo
        Instrumento instrumento = instrumentoRepository.findWithConteudoCompletoByIdAndAtivoTrue(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
        // 4) Cria a progressão totalmente ligada à matrícula

        ProgressoAluno progresso = criarNovaProgressaoPorMatricula(matricula, instrumento);
        ProgressoAluno salvo = progressoAlunoRepository.save(progresso);
        // 5) (Opcional) liga o outro lado da relação
        matricula.setProgressoAluno(salvo);
        // 6) Retorna DTO
        return progressoConverter.toProgressoAlunoDTO(salvo);
    }


    private ProgressoAluno criarNovaProgressaoPorMatricula(AlunoInstrumento matricula, Instrumento instrumento) {

        ProgressoAluno progressao = new ProgressoAluno();

        // liga todas as referências importantes
        progressao.setAluno(matricula.getAluno());
        progressao.setInstrumento(instrumento);
        progressao.setAlunoInstrumento(matricula);

        progressao.setStatus(StatusProgresso.NAO_INICIADA);
        progressao.setConcluido(false);
        progressao.setDataInicio(LocalDate.now());
        progressao.setUltimaAtualizacao(LocalDateTime.now());
        progressao.setProgressoGeral(BigDecimal.ZERO);
        progressao.setPercentualConclusao(0.0);

        // monta as disciplinas e tópicos do conteúdo ativo do instrumento
        instrumento.getConteudoAtivo().getDisciplinas().forEach(disciplina -> {
            ProgressoDisciplina pd = criarProgressoDisciplina(progressao, disciplina);
            disciplina.getTopicos().forEach(topico ->
                    pd.getTopicos().add(criarProgressoTopico(pd, topico))
            );
            progressao.getDisciplinas().add(pd);
        });

        return progressao;
    }

    @Transactional
    public ProgressoTopicoResponseDTO iniciarTopico(Long alunoId, Long topicoId) {
        alunoRepository.findById(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));

        // 2. Busca o ProgressoTopico existente
        ProgressoTopico progressoTopico = progressoTopicoRepository.findById(topicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Progresso do tópico não encontrado"));

        // 3. Verifica se pertence ao aluno
        if (!progressoTopico.getProgressoDisciplina().getAluno().getId().equals(alunoId)) {
            throw new IllegalArgumentException("Este progresso não pertence ao aluno informado");
        }


        // 5. Atualiza o status (se não estiver concluído)
        if (progressoTopico.getStatus() != StatusTopico.TOPICO_CONCLUIDO) {
            progressoTopico.setStatus(StatusTopico.TOPICO_EM_ANDAMENTO);
            progressoTopico.setDataInicio(LocalDate.now());
            progressoTopico = progressoTopicoRepository.save(progressoTopico);
        }

        // 6. Atualiza a última atualização do ProgressoDisciplina
        ProgressoDisciplina progressoDisciplina = progressoTopico.getProgressoDisciplina();
        progressoDisciplina.setUltimaAtualizacao(LocalDateTime.now());
        progressoDisciplinaRepository.save(progressoDisciplina);
        return progressoConverter.toProgressoTopicoDTO(progressoTopico);
    }


    @Transactional
    public ProgressoTopicoResponseDTO concluirTopico(Long topicoId) {

        if (topicoId == null || topicoId <= 0) {
            throw new IllegalArgumentException("ID do tópico inválido");
        }

        // Verifica se o ID existe
        if (!progressoTopicoRepository.existsById(topicoId)) {
            throw new ResourceNotFoundException("Tópico com ID " + topicoId + " não encontrado");
        }

        ProgressoTopico topico = progressoTopicoRepository.findById(topicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tópico não encontrado"));
        topico.concluir();
        topico = progressoTopicoRepository.save(topico);

        atualizarProgressoDisciplina(topico.getProgressoDisciplina().getId());

        return progressoConverter.toProgressoTopicoDTO(topico);
    }

    public List<ProgressoDetalhadoResponseDTO.ProgressoDisciplinaDTO> buscarProximasDisciplinas(Long alunoId) {
        return progressoDisciplinaRepository.findById(alunoId).stream()
                .filter(d -> !d.isConcluido())
                .map(progressoConverter::toProgressoDisciplinaDTO)
                .toList();
    }

    public List<ProgressoTopicoResponseDTO> buscarProximosTopicos(Long alunoId) {
        return progressoTopicoRepository.findByProgressoDisciplina_AlunoId(alunoId).stream()
                .filter(t -> !t.isConcluido())
                .map(progressoConverter::toProgressoTopicoDTO)
                .toList();
    }

    @Transactional
    public ProgressoTopicoResponseDTO marcarTopicoComoEmAndamento(Long topicoId) {
        ProgressoTopico topico = progressoTopicoRepository.findById(topicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tópico não encontrado"));

        topico.marcarComoEmAndamento();
        topico = progressoTopicoRepository.save(topico);

        atualizarProgressoDisciplina(topico.getProgressoDisciplina().getId());

        return progressoConverter.toProgressoTopicoDTO(topico);
    }


    public ProgressoTopicoResponseDTO atualizarStatusTopico(Long progressoTopicoId, StatusTopico novoStatus, String observacoes) {
        ProgressoTopico progressoTopico = buscarProgressoTopico(progressoTopicoId);

        atualizarProgressoTopicos(progressoTopico, novoStatus, observacoes);
        ProgressoTopico atualizado = progressoTopicoRepository.save(progressoTopico);

        atualizarProgressoDisciplina(progressoTopico.getProgressoDisciplina().getId());

        return progressoConverter.toProgressoTopicoDTO(atualizado);
    }

    // ========== MÉTODOS DE CONSULTA ========== //

    /**
     * Busca todas as progressões de um aluno (pode retornar lista vazia se não houver)
     */
    public List<ProgressoAlunoResponseDTO> buscarTodasProgressoesAluno(Long alunoId) {

        return progressoAlunoRepository.findByAlunoIdWithDetails(alunoId).stream()
                .map(progressoConverter::toProgressoAlunoDTO)
                .toList();


    }

    public void inativarProgressoDisciplinaPorId(Long progressoDisciplinaId) {
        ProgressoDisciplina progresso = progressoDisciplinaRepository
                .findById(progressoDisciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Não encontrado"));

        progresso.setAtivo(false);
        progressoDisciplinaRepository.save(progresso);
    }

    // ========== MÉTODOS PRIVADOS ========== //

    private ProgressoAluno criarNovaProgressao(Aluno aluno, Instrumento instrumento) {
        ProgressoAluno progressao = new ProgressoAluno();
        progressao.setAluno(aluno);
        progressao.setInstrumento(instrumento);
        progressao.setStatus(StatusProgresso.NAO_INICIADA);
        progressao.setDataInicio(LocalDate.now());
        progressao.setUltimaAtualizacao(LocalDateTime.now());
        progressao.setProgressoGeral(BigDecimal.ZERO);

        instrumento.getConteudoAtivo().getDisciplinas().forEach(disciplina -> {
            ProgressoDisciplina pd = criarProgressoDisciplina(progressao, disciplina);
            disciplina.getTopicos().forEach(topico -> pd.getTopicos().add(criarProgressoTopico(pd, topico)));
            progressao.getDisciplinas().add(pd);
        });

        return progressao;
    }

    public ProgressoDisciplina criarProgressoDisciplina(ProgressoAluno progressao, Disciplina disciplina) {
        // Verificação de nulidade importante
        if (progressao == null || progressao.getAluno() == null) {
            throw new IllegalArgumentException("ProgressoAluno ou Aluno associado não pode ser nulo");
        }

        ProgressoDisciplina pd = new ProgressoDisciplina();

        // Configuração correta das relações
        pd.setProgressoAluno(progressao);
        pd.setAluno(progressao.getAluno());
        pd.setDisciplina(disciplina);
        pd.setStatus(StatusProgresso.NAO_INICIADA);
        pd.setUltimaAtualizacao(LocalDateTime.now());
        pd.setProgresso(BigDecimal.ZERO);

        return pd;
    }


    public void atualizarProgressoesComNovaDisciplina(Disciplina novaDisciplina, Long instrumentoId) {
        List<ProgressoAluno> progressoes = progressoAlunoRepository.findByInstrumentoId(instrumentoId);

        for (ProgressoAluno progresso : progressoes) {
            // Verificar se a disciplina já existe no progresso
            boolean disciplinaExiste = progresso.getDisciplinas().stream()
                    .anyMatch(pd -> pd.getDisciplina().getId().equals(novaDisciplina.getId()));

            if (!disciplinaExiste) {
                ProgressoDisciplina novaProgressoDisciplina = criarProgressoDisciplina(progresso, novaDisciplina);

                // Criar progresso para os tópicos da nova disciplina
                novaDisciplina.getTopicos().forEach(topico ->
                        novaProgressoDisciplina.getTopicos().add(criarProgressoTopico(novaProgressoDisciplina, topico))
                );

                progresso.getDisciplinas().add(novaProgressoDisciplina);
                progresso.setUltimaAtualizacao(LocalDateTime.now());
            }
        }

        progressoAlunoRepository.saveAll(progressoes);
    }

    public void inativarProgressoDisciplina(Long disciplinaId) {
        List<ProgressoDisciplina> disciplinaProg = progressoDisciplinaRepository.findByDisciplinaId(disciplinaId);

        for (ProgressoDisciplina pd : disciplinaProg) {
            pd.setAtivo(false);
        }

        progressoDisciplinaRepository.saveAll(disciplinaProg);
    }

    public void atualizarProgressoesComNovoTopico(Topico topico, Long disciplinaId) {
        // Buscar ProgressoDisciplina usando o repository correto
        List<ProgressoDisciplina> progressoes = progressoDisciplinaRepository.findByDisciplinaId(disciplinaId);

        for (ProgressoDisciplina progresso : progressoes) {
            boolean topicoExiste = progresso.getTopicos().stream()
                    .anyMatch(pd -> pd.getTopico().getId().equals(topico.getId()));

            if (!topicoExiste) {
                ProgressoTopico novoProgressoTopico = criarProgressoTopico(progresso, topico);
                progresso.getTopicos().add(novoProgressoTopico);
                progresso.setUltimaAtualizacao(LocalDateTime.now());
            }
        }

        // Usar o repository correto para ProgressoDisciplina
        progressoDisciplinaRepository.saveAll(progressoes);
    }


    private ProgressoTopico criarProgressoTopico(ProgressoDisciplina pd, Topico topico) {
        ProgressoTopico pt = new ProgressoTopico();
        pt.setProgressoDisciplina(pd);
        pt.setTopico(topico);
        pt.setStatus(StatusTopico.TOPICO_NAO_INICIADO);
        pt.setUltimaAtualizacao(LocalDateTime.now());
        pt.setProgresso(BigDecimal.ZERO);
        return pt;
    }

    private void validarExistenciaProgressao(Long alunoId, Long instrumentoId) {
        if (progressoAlunoRepository.existsByAlunoIdAndInstrumentoId(alunoId, instrumentoId)) {
            throw new IllegalStateException("Progressão já existe para este aluno e instrumento");
        }
    }

    private ProgressoTopico buscarProgressoTopico(Long progressoTopicoId) {
        return progressoTopicoRepository.findById(progressoTopicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Progressão de tópico não encontrada"));
    }

    private void atualizarProgressoTopicos(ProgressoTopico progressoTopico, StatusTopico novoStatus, String observacoes) {
        progressoTopico.setStatus(novoStatus);
        progressoTopico.setObservacoes(observacoes);
        progressoTopico.setUltimaAtualizacao(LocalDateTime.now());
        progressoTopico.setProgresso(calcularProgressoPorStatus(novoStatus));
    }

    private BigDecimal calcularProgressoPorStatus(StatusTopico status) {
        return switch (status) {
            case TOPICO_CONCLUIDO -> BigDecimal.valueOf(100);
            case TOPICO_EM_ANDAMENTO -> BigDecimal.valueOf(50);
            default -> BigDecimal.ZERO;
        };
    }

    private void atualizarProgressoDisciplina(Long progressoDisciplinaId) {
        ProgressoDisciplina disciplina = progressoDisciplinaRepository.findByIdWithTopicos(progressoDisciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada"));
        disciplina.verificarConclusaoAutomatica();
        disciplina.calcularProgresso();
        progressoDisciplinaRepository.save(disciplina);
        atualizarProgressoAluno(disciplina.getProgressoAluno().getId());
    }


    private void atualizarProgressoAluno(Long progressoAlunoId) {
        ProgressoAluno progressao = progressoAlunoRepository.findByIdWithDisciplinas(progressoAlunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Progressão não encontrada"));

        progressao.calcularProgressoGeral();
        progressao.calcularPercentualConclusao();
        progressoAlunoRepository.save(progressao);
    }


    public ProgressoDetalhadoResponseDTO obterProgressoDetalhado(Long alunoId) {
        List<ProgressoAluno> progressos = progressoAlunoRepository.findByAlunoIdWithDetails(alunoId);

        if (progressos.isEmpty()) {
            throw new ResourceNotFoundException("Nenhum progresso encontrado para este aluno");
        }

        return progressoConverter.toProgressoDetalhadoDTO(progressos);
    }


    // Método para atualizar progresso
    public void atualizarProgresso(StatusTopico novoStatus) {

        ProgressoTopico progressoTopico = new ProgressoTopico();
        progressoTopico.setStatus(novoStatus);
        progressoTopico.setUltimaAtualizacao(LocalDateTime.now());

        // Calcula progresso baseado no status
        switch (novoStatus) {
            case TOPICO_CONCLUIDO:
                progressoTopico.setProgresso(BigDecimal.valueOf(100));
                break;
            case TOPICO_EM_ANDAMENTO:
                progressoTopico.setProgresso(BigDecimal.valueOf(50));
                break;
            default:
                progressoTopico.setProgresso(BigDecimal.ZERO);
        }

        // Propaga atualização para a disciplina
        if (progressoTopico.getProgressoDisciplina() != null) {
            progressoTopico.getProgressoDisciplina().
                    calcularProgresso();
        }
    }


    /**
     * Busca a progressão completa de um aluno
     */
    public ProgressoAlunoResponseDTO buscarProgressaoAluno(Long alunoId) {
        ProgressoAluno progressao = progressoAlunoRepository.findByIdWithDetails(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Progressão não encontrada"));

        return progressoConverter.toProgressoAlunoDTO(progressao);
    }

    /**
     * Obtém o resumo do progresso atual do aluno
     */
    public ProgressoResumoResponseDTO obterResumoProgresso(Long alunoId) {
        List<ProgressoAluno> progressoes = progressoAlunoRepository.findByAlunoIdWithDetails(alunoId);

        if (progressoes.isEmpty()) {
            throw new ResourceNotFoundException("Nenhuma progressão encontrada para este aluno");
        }

        ProgressoResumoResponseDTO resumo = new ProgressoResumoResponseDTO();
        resumo.setAlunoId(alunoId);
        resumo.setAlunoNome(progressoes.get(0).getAluno().getNome());

        // Calcula totais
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

        resumo.setTotalDisciplinas(totalDisciplinas);
        resumo.setDisciplinasConcluidas(disciplinasConcluidas);
        resumo.setTotalTopicos(totalTopicos);
        resumo.setTopicosConcluidos(topicosConcluidos);

        if (totalDisciplinas > 0) {
            resumo.setProgressoGeral(BigDecimal.valueOf(disciplinasConcluidas)
                    .divide(BigDecimal.valueOf(totalDisciplinas), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        } else {
            resumo.setProgressoGeral(BigDecimal.ZERO);
        }

        return resumo;
    }


}

