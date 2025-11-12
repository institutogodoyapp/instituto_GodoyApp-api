package com.alangodoy.studioApp.business.prestacoesServicos.services;

import com.alangodoy.studioApp.business.prestacoesServicos.converters.CategoriaServicoConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.converters.ServicoMusicalConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.ServicoMusicalResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.CategoriaServicoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ServicoMusicalResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.MonetaryConverter;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.CategoriaServico;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ServicoMusical;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.CategoriaServicoRepository;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.ServicoMusicalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoMusicalService {

    private final ServicoMusicalRepository repository;
    private final ServicoMusicalConverter converter;
    private final CategoriaServicoRepository categoriaServicoRepository;
    private final CategoriaServicoConverter categoriaServicoConverter;



    public List<ServicoMusicalResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(converter::toDTO)
                .toList();
    }

    public ServicoMusicalResponseDTO buscarPorId(Long id) {
        return converter.toDTO(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrada")));
    }

    public ServicoMusicalResponseDTO salvar(ServicoMusicalResquestDTO dto) {

        // 1. Validação da categoria
        if (dto.getCategoriaId() == null) {
            throw new ConflitException("ID da categoria é obrigatório");
        }

        // 2. Verifica se a categoria existe
        CategoriaServico categoria = categoriaServicoRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com ID: " + dto.getCategoriaId()));
        // 3. Converte DTO para entidade
        ServicoMusical entidade = converter.toEntity(dto);

        // 4. Associa a categoria encontrada
        entidade.setCategoria(categoria);

        // 5. Salva no banco
        ServicoMusical salvo = repository.save(entidade);

        return converter.toDTO(salvo);
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    @Transactional

    public ServicoMusicalResponseDTO atualizarParcialmenteServico(Long id, Map<String, Object> updates) {
        ServicoMusical servico = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrada"));
        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!servico.getNome().equals(novoNome)) {
                if (categoriaServicoRepository.existsByNome(novoNome)) {
                    throw new ConflitException("Já existe uma categoria com este nome");
                }
            }
        }

        if (updates.containsKey("precoHora")) {
            Object preco = updates.get("precoHora");

            try {
                BigDecimal precoHora  = MonetaryConverter.convertSafely(preco);

                servico.setPrecoHora(precoHora);
                updates.remove("precoHora");
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Formato inválido para precoHora: " + preco);
            }
        }
        try {
            EntityUpdate.updatePartialEntity(servico, updates);
            log.info("preco por hora: {} ", servico.getPrecoHora());
            return converter.toDTO(repository.save(servico));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }




    @Transactional
    public CategoriaServicoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        CategoriaServico categoria = categoriaServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));
        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!categoria.getNome().equals(novoNome)) {
                if (categoriaServicoRepository.existsByNome(novoNome)) {
                    throw new ConflitException("Já existe uma categoria com este nome");
                }
            }
        }

        try {
            EntityUpdate.updatePartialEntity(categoria, updates);
            return categoriaServicoConverter.toDTO(categoriaServicoRepository.save(categoria));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }
}
