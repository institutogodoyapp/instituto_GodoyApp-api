package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.aluno.ProfessorConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.ProfessorRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.ProfessorResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Instrumento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Professor;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.InstrumentoRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.ProfessorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProfessorService {


    private final ProfessorRepository professorRepository;
    private final ProfessorConverter professorConverter;
    private final InstrumentoRepository instrumentoRepository;


    @Transactional
    public ProfessorResponseDTO cadastrarProfessor(ProfessorRequestDTO professorDTO) {
        // Verifica se o professor já existe por CPF
        if (professorRepository.existsByCpfAndAtivoTrue(professorDTO.getCpf())) {
            throw new ConflitException("Já existe um professor cadastrado com este CPF");
        }


        // Converte DTO para entidade
        Professor professor = new Professor();
        professor.setNome(professorDTO.getNome());
        professor.setEmail(professorDTO.getEmail());
        professor.setCpf(professorDTO.getCpf());
        professor.setTelefone(professorDTO.getTelefone());

        // Busca e associa todos os instrumentos se a lista estiver vazia (caso atual)
        if (professorDTO.getInstrumentosIds().isEmpty()) {
            List<Instrumento> todosInstrumentos = instrumentoRepository.findAll();
            professor.setInstrumentos(new HashSet<>(todosInstrumentos));
        } else {
            // Caso futuro onde se especifica quais instrumentos o professor ensina
            Set<Instrumento> instrumentos = new HashSet<>(instrumentoRepository.findAllById(professorDTO.getInstrumentosIds()));
            professor.setInstrumentos(instrumentos);
        }

        // Salva no banco
        Professor professorSalvo = professorRepository.save(professor);

        // Converte para DTO de resposta
        return professorConverter.toDTO(professorSalvo);
    }

    @Transactional
    public void deletarProfessor (Long idProfessor) {
        Professor professor = professorRepository.findById(idProfessor).
                orElseThrow(() -> new ResourceNotFoundException("professor nao encontrado"));

        professor.setAtivo(false);

        for (Instrumento instrumento : professor.getInstrumentos()) {
            instrumento.setAtivo(false);
        }

        professorRepository.save(professor);
    }



    public Professor encontrarProfessorParaInstrumento(Long instrumentoId,Long professorId) {
        // 1. Busca professores específicos ou genéricos

        Optional<Professor> professor = professorRepository.findByIdAndAtivoTrue(professorId);

        if (professor.isEmpty()) {
            return findTeacherFallback(instrumentoId);
        }
        return professor.orElse(null);


    }

    private Professor findTeacherFallback(Long instrumentoId){
        List<Professor> professores = professorRepository
                .findProfessoresDisponiveisParaInstrumentoAndAtivoTrue(instrumentoId);

        // 2. Se não encontrar, tenta professores genéricos como fallback
        if (professores.isEmpty()) {
            professores = professorRepository.findProfessoresGenericos();
        }

        // 3. Último fallback: qualquer professor disponível
        if (professores.isEmpty()) {
            professores = professorRepository.findAll();
        }

        if (professores.isEmpty()) {
            throw new ResourceNotFoundException("Não há professores disponíveis na escola");
        }


        // Retorna o primeiro professor disponível (sem balanceamento de carga)
        return professores.get(0);
    }

    public List<ProfessorResponseDTO> listarTodos () {
        return professorRepository.findAll()
                .stream()
                .map(professorConverter::toDTO)  // Usando o construtor especial
                .toList();
    }

    public ProfessorResponseDTO getById (Long id) {
        return professorConverter.toDTO(professorRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Professor nao encontrado. tente novamente!")));
    }


    public ProfessorResponseDTO getByAlunoId (Long id) {
        return professorConverter.toDTO(professorRepository.findByAlunoId(id).orElseThrow(() ->
                new ResourceNotFoundException("Professor nao encontrado. tente novamente!")));
    }

    @Transactional
    public ProfessorResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professor não encontrada"));

        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!professor.getNome().equals(novoNome) && professorRepository.existsByNomeAndAtivoTrue(novoNome)) {
                    throw new ConflitException("Já existe este nome");
                }
            }


        try {
            EntityUpdate.updatePartialEntity(professor, updates);
            return professorConverter.toDTO(professorRepository.save(professor));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }



    @Transactional
    public void atualizarProfessorPorId(Long id, ProfessorRequestDTO dto){

        Professor entity = professorRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Professor não encontrado"));

        Professor professorAtualizado = Professor.builder()
                .email(dto.getEmail() != null ? dto.getEmail() :
                        entity.getEmail())
                .nome(dto.getNome() != null ? dto.getNome() :
                        entity.getNome())
                .id(entity.getId())
                .cpf(dto.getCpf() != null ? dto.getCpf() :
                        entity.getCpf())
                .telefone(dto.getTelefone() != null ? dto.getTelefone() :
                        entity.getTelefone())
                .build();

        if (!dto.getInstrumentosIds().isEmpty()) {
            Set<Instrumento> instrumentosAtualizados = new HashSet<>(instrumentoRepository.findAllById(dto.getInstrumentosIds()));
            professorAtualizado.setInstrumentos(instrumentosAtualizados);
        } else {
            professorAtualizado.setInstrumentos(entity.getInstrumentos());
        }

        professorRepository.save(professorAtualizado);
    }


}
