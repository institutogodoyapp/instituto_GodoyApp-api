package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.converter.receita.DespesasEscolaConverter;
import com.alangodoy.studioApp.business.escola.dto.in.receita.DespesasEscolaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaResumo;
import com.alangodoy.studioApp.business.escola.dto.out.receita.DespesasEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.MonetaryConverter;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.CategoriaDespesasEscola;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.DespesasEscola;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.CategoriaDespesasEscolaRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.DespesasEscolaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DespesaEscolaService {

    private final DespesasEscolaRepository despesaRepository;
    private final CategoriaDespesasEscolaRepository categoriaRepository;
    private final DespesasEscolaConverter despesasConverter;


    @Transactional
    public DespesasEscolaResponseDTO criarDespesa(DespesasEscolaRequestDTO despesaDTO) {
        DespesasEscola despesa = new DespesasEscola();
        despesa.setDescricao(despesaDTO.getDescricao());
        despesa.setValor(despesaDTO.getValor());
        despesa.setData(despesaDTO.getData());

        log.info("Categoria id: {}", despesaDTO.getCategoriaId());

        CategoriaDespesasEscola categoria = categoriaRepository.findById(despesaDTO.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        despesa.setCategoria(categoria);

        despesa = despesaRepository.save(despesa);
        return despesasConverter.toDTO(despesa);
    }

    public List<DespesasEscolaResponseDTO> listarTodas() {
        return despesaRepository.findAll().stream()
                .map(despesasConverter::toDTO)
                .toList();
    }

    public List<DespesasEscolaResponseDTO> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return despesaRepository.findByDataBetween(inicio, fim).stream()
                .map(despesasConverter::toDTO)
                .toList();
    }

    public List<DespesasEscolaResponseDTO> listarPorCategoria(Long categoriaId) {
        return despesaRepository.findByCategoriaId(categoriaId).stream()
                .map(despesasConverter::toDTO)
                .toList();
    }

    public List<DespesasEscolaResponseDTO> listarPorCategoriaEPeriodo(Long categoriaId, LocalDate inicio, LocalDate fim) {
        return despesaRepository.findByCategoriaAndPeriodo(categoriaId, inicio, fim).stream()
                .map(despesasConverter::toDTO)
                .toList();
    }

    public BigDecimal calcularTotalDespesasPeriodo(LocalDate inicio, LocalDate fim) {
        BigDecimal total = despesaRepository.sumValorByPeriodo(inicio, fim);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal calcularTotalDespesas(List<DespesasEscolaResponseDTO> despesas) {

        if (despesas == null || despesas.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return despesas.stream()
                .map(DespesasEscolaResponseDTO::getValor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }


    public BigDecimal calcularTotalPorCategoria(Long categoriaId, LocalDate inicio, LocalDate fim) {
        BigDecimal total = despesaRepository.sumValorByCategoriaAndPeriodo(categoriaId, inicio, fim);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<CategoriaResumo> calcularTotalPorTodasCategorias(LocalDate inicio, LocalDate fim) {
        return categoriaRepository.findAll()
                .stream()
                .map(categoria -> {
                    BigDecimal total = despesaRepository.sumValorByCategoriaAndPeriodo(
                            categoria.getId(), inicio, fim);
                    return new CategoriaResumo(
                            categoria.getNome(),
                            total != null ? total : BigDecimal.ZERO
                    );
                })
                .toList();
    }


    @Transactional
    public void deletarDespesa(Long id) {

        despesaRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Despesa inexistente"));

        despesaRepository.deleteById(id);


    }


    @Transactional
    public DespesasEscolaResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        DespesasEscola despesas = despesaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));
        String valorKey = "valor";
        if (updates.containsKey(valorKey)) {
            Object valorObtido = updates.get(valorKey);
            try {

                BigDecimal despesaValor = MonetaryConverter.convertSafely(valorObtido);
                despesas.setValor(despesaValor);
                updates.remove(valorKey);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Formato inválido para precoHora: " + valorObtido);
            }
        }
        try {
            EntityUpdate.updatePartialEntity(despesas, updates);
            return despesasConverter.toDTO(despesaRepository.save(despesas));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }


}



