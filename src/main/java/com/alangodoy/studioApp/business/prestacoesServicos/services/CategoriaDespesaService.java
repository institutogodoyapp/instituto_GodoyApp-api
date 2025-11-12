package com.alangodoy.studioApp.business.prestacoesServicos.services;

import com.alangodoy.studioApp.business.prestacoesServicos.converters.receita.CategoriaDespesaConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita.CategoriaDespesaRequestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.CategoriaDespesaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.CategoriaDespesa;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.financeiro.CategoriaDespesaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaDespesaService {

    private final CategoriaDespesaRepository categoriaRepository;
    private final CategoriaDespesaConverter categoriaDespesasConverter;


    @Transactional
    public CategoriaDespesaResponseDTO criarCategoriaDespesa(CategoriaDespesaRequestDTO categoriaDTO) {
        CategoriaDespesa categoria = new CategoriaDespesa();
        categoria.setNome(categoriaDTO.getNome());
        categoria.setDescricao(categoriaDTO.getDescricao());
        categoria = categoriaRepository.save(categoria);
        return categoriaDespesasConverter.toDTO(categoria);
    }

    @Transactional
    public CategoriaDespesaResponseDTO atualizarCategoriaDespesa(Long id, CategoriaDespesaRequestDTO categoriaDTO) {
        CategoriaDespesa categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        categoria.setNome(categoriaDTO.getNome());
        categoria.setDescricao(categoriaDTO.getDescricao());
        categoria = categoriaRepository.save(categoria);
        return categoriaDespesasConverter.toDTO(categoria);
    }

    public List<CategoriaDespesaResponseDTO> listarTodasCategoriaDespesa() {

            List<Object[]> results = categoriaRepository.findAllWithDespesaFlag();

            return results.stream()
                    .map(result -> {
                        CategoriaDespesa categoria = (CategoriaDespesa) result[0];
                        boolean temDespesas = (Boolean) result[1];

                        CategoriaDespesaResponseDTO dto = categoriaDespesasConverter.toDTO(categoria);
                        dto.setComDespesa(temDespesas);
                        return dto;
                    })
                    .toList();
    }

    public CategoriaDespesaResponseDTO buscarCatDespesaPorId(Long id) {
        return categoriaRepository.findById(id)
                .map(categoriaDespesasConverter::toDTO)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
    }

    @Transactional
    public CategoriaDespesaResponseDTO atualizarCatDespesaParcialmente(Long id, Map<String, Object> updates) {
        log.info("number: {}", id);
        CategoriaDespesa categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        // Validação especial para nome único
        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!categoria.getNome().equals(novoNome)) {
                if (categoriaRepository.existsByNomeAndAtivoTrue(novoNome)) {
                    throw new ConflitException("Já existe uma categoria com este nome");
                }
            }
        }

        try {
            EntityUpdate.updatePartialEntity(categoria, updates);
            return categoriaDespesasConverter.toDTO(categoriaRepository.save(categoria));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }


    @Transactional
    public void deletarCategoriaDespesa(Long id) {
        categoriaRepository.deleteById(id);
    }


}
