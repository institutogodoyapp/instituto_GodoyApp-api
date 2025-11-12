package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.conteudo.ConteudoProgramaticoConverter;
import com.alangodoy.studioApp.business.escola.converter.conteudo.DisciplinaConverter;
import com.alangodoy.studioApp.business.escola.converter.conteudo.TopicoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.conteudo.ConteudoProgramaticoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.conteudo.DisciplinaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.conteudo.TopicoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.ConteudoProgramaticoResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DisciplinaResponseDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.ConteudoProgramatico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Disciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoDisciplina;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ConteudoProgramaticoService {

    private final InstrumentoRepository instrumentoRepository;
    private final ConteudoProgramaticoRepository conteudoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final TopicoRepository topicoRepository;
    private final ConteudoProgramaticoConverter conteudoMapper;
    private final ProgressoTopicoRepository progressoTopicoRepository;
    private final DisciplinaConverter disciplinaConverter;
    private final TopicoConverter topicoConverter;
    private final ProgressoService progressoService;


    /**
     * Cria um novo conteúdo programático para um instrumento
     */
    public ConteudoProgramaticoResponseDTO criarConteudoCompleto(Long instrumentoId, ConteudoProgramaticoRequestDTO dto) {

        log.info("Iniciando ConteudoProgramatico completo, instrumento id = {}", instrumentoId);
        log.info("Iniciando ConteudoProgramatico completo, dto= {}", dto.getDisciplinas());
        Instrumento instrumento = buscarInstrumentoValido(instrumentoId);
        log.info("buscou instrumento, este= {}", instrumento.getNome());
        validarConteudoExistente(instrumento);

        ConteudoProgramatico conteudo = conteudoMapper.toCPEntity(dto, instrumento);
        conteudo.setInstrumento(instrumento);
log.info("proximo sera salvamento ");
        ConteudoProgramatico conteudoSalvo = conteudoRepository.save(conteudo);
        return conteudoMapper.toCPDTO(conteudoSalvo);
    }

    /**
     * Atualiza todo o conteúdo programático de um instrumento
     */
    public ConteudoProgramaticoResponseDTO atualizarConteudoCompleto(Long instrumentoId, ConteudoProgramaticoRequestDTO dto) {
        Instrumento instrumento = buscarInstrumentoValido(instrumentoId);
        ConteudoProgramatico conteudoExistente = instrumento.getConteudoAtivo();

        if (conteudoExistente == null) {
            throw new ResourceNotFoundException("Instrumento não possui conteúdo programático para atualizar");
        }

        // Atualiza propriedades básicas
        conteudoMapper.updateFromDTO(dto, conteudoExistente);

        // Processa hierarquia completa
        processarAtualizacaoDisciplinas(conteudoExistente, dto.getDisciplinas());

        ConteudoProgramatico conteudoAtualizado = conteudoRepository.save(conteudoExistente);
        return conteudoMapper.toCPDTO(conteudoAtualizado);
    }

    // ========== OPERAÇÕES DE DISCIPLINAS ========== //

    /**
     * Adiciona uma nova disciplina ao conteúdo existente
     */
    public DisciplinaResponseDTO adicionarDisciplina(DisciplinaRequestDTO disciplinaDTO) {
        ConteudoProgramatico conteudo = buscarConteudoPorInstrumentoId(disciplinaDTO.getInstrumentoId());
        ProgressoDisciplina progressoDisciplina = new ProgressoDisciplina();
        log.info("INiciando Disciplina adicional, conteudo= {} ", conteudo.getInstrumento());
        Disciplina disciplina = new Disciplina();
        disciplina.setNome(disciplinaDTO.getNome());
        disciplina.setDescricao(disciplinaDTO.getDescricao());
        disciplina.setOrdem(disciplinaDTO.getOrdem());
        disciplina.setConteudo(conteudo);
        log.info("INiciando Disciplina adicional, disciplina= {} ", disciplina.getNome());
        log.info("proximo sera salvamento ");
        Disciplina disciplinaSalva = disciplinaRepository.save(disciplina);

        progressoService.atualizarProgressoesComNovaDisciplina(disciplina, disciplinaDTO.getInstrumentoId());

        return disciplinaConverter.toDisciplinaDTO(disciplinaSalva);
    }

    /**
     * Atualiza uma disciplina existente
     */
    public DisciplinaResponseDTO atualizarDisciplina(Long disciplinaId, DisciplinaRequestDTO disciplinaDTO) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada"));

        disciplina.setNome(disciplinaDTO.getNome());
        disciplina.setDescricao(disciplinaDTO.getDescricao());
        disciplina.setOrdem(disciplinaDTO.getOrdem());

        Disciplina disciplinaAtualizada = disciplinaRepository.save(disciplina);

        progressoService.atualizarProgressoesComNovaDisciplina(disciplina, disciplinaDTO.getInstrumentoId());
        return disciplinaConverter.toDisciplinaDTO(disciplinaAtualizada);
    }

    @Transactional
    public void inativarDisciplina(Long disciplinaId) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new EntityNotFoundException("Conteúdo não encontrado"));

        disciplina.setAtivo(false);

        for (Topico topico : disciplina.getTopicos()) {
            topico.setAtivo(false);
        }
        disciplinaRepository.save(disciplina); // O cascade deve cuidar de salvar as mudanças nos filhos
    }

    public List<DisciplinaResponseDTO> listarTodas() {
        return disciplinaRepository.findAll().stream()
                .map(disciplinaConverter::toDisciplinaDTO)
                .collect(Collectors.toList());
    }

    // ========== OPERAÇÕES DE TÓPICOS ========== //

    /**
     * Adiciona um novo tópico a uma disciplina
     */
    public TopicoResponseDTO adicionarTopico(Long disciplinaId, TopicoRequestDTO topicoDTO) {

        log.info("fui chamada: {}", disciplinaId);
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada"));

        Topico topico = new Topico();
        topico.setNome(topicoDTO.getNome());
        topico.setOrdem(topicoDTO.getOrdem());
        topico.setDisciplina(disciplina);

        Topico topicoSalvo = topicoRepository.save(topico);

        progressoService.atualizarProgressoesComNovoTopico(topico, disciplinaId);

        return topicoConverter.toTopicoDTO(topicoSalvo);
    }

    /**
     * Atualiza um tópico existente
     */
    public TopicoResponseDTO atualizarTopico(Long topicoId, TopicoRequestDTO topicoDTO) {
        Topico topico = topicoRepository.findById(topicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tópico não encontrado"));

        Disciplina disciplina = disciplinaRepository.findByTopicoId(topicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina para topico não encontrada"));

        topico.setNome(topicoDTO.getNome());
        topico.setOrdem(topicoDTO.getOrdem());

        Topico topicoAtualizado = topicoRepository.save(topico);

        progressoService.atualizarProgressoesComNovoTopico(topico, disciplina.getId());
        return topicoConverter.toTopicoDTO(topicoAtualizado);
    }

    @Transactional
    public void inativarTopico(Long topicoId) {
        log.info("fui chamada: {}", topicoId);
        Topico conteudo = topicoRepository.findById(topicoId)
                .orElseThrow(() -> new EntityNotFoundException("Conteúdo não encontrado"));
        log.info("conteudo: {}", conteudo.getNome());
        log.info("status do topico: {}", conteudo.getAtivo());
        conteudo.setAtivo(false);
        log.info("status do topico apos: {}", conteudo.getAtivo());
        topicoRepository.save(conteudo); // O cascade deve cuidar de salvar as mudanças nos filhos
    }

    public List<TopicoResponseDTO> listarPorDisciplina(Long disciplinaId) {
        return topicoRepository.findByDisciplinaId(disciplinaId).stream()
                .map(topicoConverter::toTopicoDTO)
                .collect(Collectors.toList());
    }

    // ========== CONSULTAS ========== //

    /**
     * Busca o conteúdo completo de um instrumento
     */
    public ConteudoProgramaticoResponseDTO buscarConteudoCompleto(Long instrumentoId) {

        Instrumento instrumento = instrumentoRepository.findWithConteudoCompletoById(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
        ConteudoProgramatico conteudoAtivo = instrumento.getConteudoAtivo();

        if (conteudoAtivo == null) {
            throw new ResourceNotFoundException("Conteúdo programático ativo não encontrado para este instrumento");
        }

        return conteudoMapper.toCPDTO(conteudoAtivo);
    }
    /**
     * Lista todos os conteúdos programáticos (para administração)
     */
    public List<ConteudoProgramaticoResponseDTO> listarTodosConteudos() {
        return conteudoRepository.findAll().stream()
                .map(conteudoMapper::toCPDTO)
                .collect(Collectors.toList());
    }

    // ========== MÉTODOS PRIVADOS ========== //

    private Instrumento buscarInstrumentoValido(Long instrumentoId) {
        return instrumentoRepository.findById(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
    }

    private void validarConteudoExistente(Instrumento instrumento) {
        if (conteudoRepository.existsByInstrumentoAndAtivoTrue(instrumento)) {
            throw new ConflitException("Instrumento já possui conteúdo programático ativo");
        }
    }

    private ConteudoProgramatico buscarConteudoPorInstrumentoId(Long instrumentoId) {
        return instrumentoRepository.findWithConteudoCompletoById(instrumentoId)
                .map(Instrumento::getConteudoAtivo)
                .orElseThrow(() -> new ResourceNotFoundException("Conteúdo programático não encontrado"));
    }

    private void processarAtualizacaoDisciplinas(ConteudoProgramatico conteudo, List<DisciplinaRequestDTO> disciplinasDTO) {
        // Mapeia disciplinas existentes para atualização
        Map<Long, Disciplina> disciplinasExistentes = conteudo.getDisciplinas().stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));

        // Processa cada disciplina do DTO
        disciplinasDTO.forEach(disciplinaDTO -> {
            if (disciplinaDTO.getId() != null && disciplinasExistentes.containsKey(disciplinaDTO.getId())) {
                // Atualiza disciplina existente
                Disciplina disciplina = disciplinasExistentes.get(disciplinaDTO.getId());
                disciplina.setNome(disciplinaDTO.getNome());
                disciplina.setDescricao(disciplinaDTO.getDescricao());
                disciplina.setOrdem(disciplinaDTO.getOrdem());
                processarAtualizacaoTopicos(disciplina, disciplinaDTO.getTopicos());
            } else {
                // Cria nova disciplina
                Disciplina novaDisciplina = new Disciplina();
                novaDisciplina.setNome(disciplinaDTO.getNome());
                novaDisciplina.setDescricao(disciplinaDTO.getDescricao());
                novaDisciplina.setOrdem(disciplinaDTO.getOrdem());
                novaDisciplina.setConteudo(conteudo);

                // Cria tópicos
                disciplinaDTO.getTopicos().forEach(topicoDTO -> {
                    Topico topico = new Topico();
                    topico.setNome(topicoDTO.getNome());
                    topico.setOrdem(topicoDTO.getOrdem());
                    topico.setDisciplina(novaDisciplina);
                    novaDisciplina.getTopicos().add(topico);
                });

                conteudo.getDisciplinas().add(novaDisciplina);
            }
        });

        // Remove disciplinas não incluídas no DTO
        List<Long> idsDisciplinas = disciplinasDTO.stream()
                .map(DisciplinaRequestDTO::getId)
                .filter(Objects::nonNull)
                .toList();

        conteudo.getDisciplinas().removeIf(d -> !idsDisciplinas.contains(d.getId()));
    }

    private void processarAtualizacaoTopicos(Disciplina disciplina, List<TopicoRequestDTO> topicosDTO) {
        Map<Long, Topico> topicosExistentes = disciplina.getTopicos().stream()
                .collect(Collectors.toMap(Topico::getId, Function.identity()));

        topicosDTO.forEach(topicoDTO -> {
            if (topicoDTO.getId() != null && topicosExistentes.containsKey(topicoDTO.getId())) {
                // Atualiza tópico existente
                Topico topico = topicosExistentes.get(topicoDTO.getId());
                topico.setNome(topicoDTO.getNome());
                topico.setOrdem(topicoDTO.getOrdem());
            } else {
                // Cria novo tópico
                Topico novoTopico = new Topico();
                novoTopico.setNome(topicoDTO.getNome());
                novoTopico.setOrdem(topicoDTO.getOrdem());
                novoTopico.setDisciplina(disciplina);
                disciplina.getTopicos().add(novoTopico);
            }
        });
    }


   @Transactional
    public void inativarConteudo(Long conteudoId) {
        ConteudoProgramatico conteudo = conteudoRepository.findById(conteudoId)
                .orElseThrow(() -> new EntityNotFoundException("Conteúdo não encontrado"));

        conteudo.setAtivo(false);

        for (Disciplina disciplina : conteudo.getDisciplinas()) {
            disciplina.setAtivo(false);

            for (Topico topico : disciplina.getTopicos()) {
                topico.setAtivo(false);
            }
        }

        conteudoRepository.save(conteudo); // O cascade deve cuidar de salvar as mudanças nos filhos
    }


    @Transactional
    public ConteudoProgramaticoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        ConteudoProgramatico conteudo = conteudoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conteudo não encontrado"));

        try {
            EntityUpdate.updatePartialEntity(conteudo, updates);
            return conteudoMapper.toCPDTO(conteudoRepository.save(conteudo));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }


}