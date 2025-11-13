package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.conteudo.ConteudoProgramaticoConverter;
import com.alangodoy.studioApp.business.escola.converter.instrumento.InstrumentoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.conteudo.ConteudoProgramaticoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.in.instrumento.InstrumentoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.instrumento.InstrumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.enums.escola.InstrumentoTipo;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.ConteudoProgramatico;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.ConteudoProgramaticoRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.DisciplinaRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.InstrumentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstrumentoService {


    private final InstrumentoRepository instrumentoRepository;
    private final InstrumentoConverter instrumentoConverter;
    private final ConteudoProgramaticoConverter conteudoConverter;
    private final ConteudoProgramaticoRepository conteudoProgramaticoRepository;
    private final ConteudoProgramaticoService conteudoProgramaticoService;

    @Transactional
    public InstrumentoResponseDTO cadastrarInstrumento(InstrumentoRequestDTO instrumentoDTO) {

        ConteudoProgramaticoRequestDTO conteudo = new ConteudoProgramaticoRequestDTO();
        // Valida se o instrumento já existe pelo nome
        if (instrumentoRepository.existsByNomeIgnoreCaseAndAtivoTrue(instrumentoDTO.getNome())) {
            throw new ConflitException("Já existe um instrumento com este nome");
        }

        // Converte DTO para entidade
        Instrumento instrumento = instrumentoConverter.toInstrumentoEntity(instrumentoDTO);

        // Persiste no banco de dados
        Instrumento instrumentoSalvo = instrumentoRepository.save(instrumento);

        log.info("Cadastrando instrumento: {}", instrumento.getId());
        conteudoProgramaticoService.criarConteudoCompleto(instrumentoSalvo.getId(), conteudo);
        log.info("Criou conteudo: {}", conteudo.getId());

        // Converte para DTO de resposta
        return instrumentoConverter.toInstrumentoDTO(instrumentoSalvo);
    }

    public List<InstrumentoResponseDTO> listarPorTipo(InstrumentoTipo categoria) {
        return instrumentoConverter.toDTOList(instrumentoRepository.findByTipo(categoria));
    }

    public List<InstrumentoResponseDTO> byProfessorId (Long idProfessor) {
        List<Instrumento> instrumentos = instrumentoRepository.findInstrumentosByProfessorId(idProfessor);
        return instrumentos.stream()
                           .map(instrumentoConverter::toInstrumentoDTO)
                           .toList();

    }


    public List<InstrumentoResponseDTO> listarTodos() {
        // Busca todos os instrumentos do banco
        List<Instrumento> instrumentos = instrumentoRepository.findAllByAtivoTrue();

        // Converte cada Instrumento para InstrumentoDTO
        return instrumentos.stream()
                .map(instrumentoConverter::toInstrumentoDTO)
                .toList();


    }

    @Transactional
    public InstrumentoResponseDTO criarOuReativarInstrumento(InstrumentoRequestDTO instrumentoDTO) {

        Optional<Instrumento> instrumentoExiste = instrumentoRepository.findByNomeIgnoreCase(instrumentoDTO.getNome());

        if (instrumentoExiste.isPresent()) {
            Instrumento instrumento = instrumentoExiste.get();

            if (instrumento.isAtivo()) {
                throw new ConflitException("ja existe um instrumento com este nome");
            } else {
                return reativarInstrumento(instrumento.getId(), instrumentoDTO);
            }

        } else {
            return cadastrarInstrumento(instrumentoDTO);
        }
    }

    @Transactional
    public InstrumentoResponseDTO atualizarInstrumentoNaCriacao(Long id, InstrumentoRequestDTO dto) {
        log.info("atualizarInstrumentoNaCriacao: {}", id);
        Instrumento entity = instrumentoRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Professor não encontrado"));

        Instrumento instrumentoAtualizado = Instrumento.builder()
                .tipo(dto.getTipo() != null ? dto.getTipo() :
                        entity.getTipo())
                .nome(dto.getNome() != null ? dto.getNome() :
                        entity.getNome())
                .id(entity.getId())
                .ativo(true)
                .statusEntity(StatusSoft.REATIVADO)
                .quantidadeDeAluno(dto.getQuantidadeDeAluno() != null ? dto.getQuantidadeDeAluno() :
                        entity.getQuantidadeDeAluno())
                .conteudoProgramatico(conteudoConverter.toCPEntityList(dto.getConteudoProgramatico()))
                .build();
        Instrumento instrumentoSalvo = instrumentoRepository.save(instrumentoAtualizado);

        return instrumentoConverter.toInstrumentoDTO(instrumentoSalvo);
    }

    @Transactional
    public InstrumentoResponseDTO reativarInstrumento(Long instrumentoId, InstrumentoRequestDTO instrumentoDTONovo) {

        Instrumento instrumento = instrumentoRepository.findWithConteudoById(instrumentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));

        instrumento.setAtivo(true);
        instrumento.setNome(instrumentoDTONovo.getNome());
        instrumento.setTipo(instrumentoDTONovo.getTipo());
        instrumento.setStatusEntity(StatusSoft.REATIVADO);
        instrumento.setQuantidadeDeAluno(instrumentoDTONovo.getQuantidadeDeAluno());

        Optional<ConteudoProgramatico> conteudoOpt = conteudoProgramaticoRepository
                .findByInstrumentoId(instrumentoId);

        if (conteudoOpt.isPresent()) {
            ConteudoProgramatico conteudo = conteudoOpt.get();
            conteudo.setAtivo(true);
            conteudo.setStatus(StatusSoft.REATIVADO);
            conteudoProgramaticoRepository.save(conteudo);
        }
        Instrumento instrumentoSalvo = instrumentoRepository.save(instrumento);

        return instrumentoConverter.toInstrumentoDTO(instrumentoSalvo);
    }

    @Transactional
    public void deletarInstrumento(Long id) {

        Instrumento instrumento = instrumentoRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("instrumento não encontrado"));
        instrumento.setAtivo(false);

        for (ConteudoProgramatico conteudo : instrumento.getConteudoProgramatico()) {
            conteudo.setAtivo(false);
        }
        instrumentoRepository.save(instrumento);
    }

    @Transactional
    public InstrumentoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Instrumento categoria = instrumentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!categoria.getNome().equals(novoNome) && instrumentoRepository.existsByNomeAndAtivoTrue(novoNome)) {
                throw new ConflitException("Já existe uma categoria com este nome");
            }
        }


        try {
            EntityUpdate.updatePartialEntity(categoria, updates);
            return instrumentoConverter.toInstrumentoDTO(instrumentoRepository.save(categoria));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }
}


