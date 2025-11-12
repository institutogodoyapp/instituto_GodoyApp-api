package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.receita.CategoriaDespesasEscolaConverter;
import com.alangodoy.studioApp.business.escola.dto.in.receita.CategoriaDespesasEscolaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaDespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.CategoriaDespesasEscolaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoriaDespesasEscolaService {

    private final CategoriaDespesasEscolaRepository categoriaRepository;
    private final CategoriaDespesasEscolaConverter categoriaDespesasConverter;


    @Transactional
    public CategoriaDespesasEscolaResponseDTO criarCategoriaDespesa(CategoriaDespesasEscolaRequestDTO categoriaDTO) {
        CategoriaDespesasEscola categoria = new CategoriaDespesasEscola();
        categoria.setNome(categoriaDTO.getNome());
        categoria.setDescricao(categoriaDTO.getDescricao());
        categoria = categoriaRepository.save(categoria);
        return categoriaDespesasConverter.toDTO(categoria);
    }
    


    @Transactional
    public CategoriaDespesasEscolaResponseDTO atualizarCategoriaDespesa(Long id, CategoriaDespesasEscolaRequestDTO categoriaDTO) {
        CategoriaDespesasEscola categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada no momento"));

        categoria.setNome(categoriaDTO.getNome());
        categoria.setDescricao(categoriaDTO.getDescricao());
        categoria = categoriaRepository.save(categoria);
        return categoriaDespesasConverter.toDTO(categoria);
    }

    public List<CategoriaDespesasEscolaResponseDTO> listarTodasCategoriaDespesa() {
        return categoriaRepository.findAll().stream()
                .map(categoriaDespesasConverter::toDTO)
                .toList();
    }

    public CategoriaDespesasEscolaResponseDTO buscarCatDespesaPorId(Long id) {
        return categoriaRepository.findById(id)
                .map(categoriaDespesasConverter::toDTO)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
    }

    @Transactional
    public CategoriaDespesasEscolaResponseDTO atualizarCatDespesaParcialmente(Long id, Map<String, Object> updates) {
        CategoriaDespesasEscola categoria = categoriaRepository.findById(id)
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
