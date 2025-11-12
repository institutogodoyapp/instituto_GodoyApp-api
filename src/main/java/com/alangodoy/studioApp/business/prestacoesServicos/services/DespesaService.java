package com.alangodoy.studioApp.business.prestacoesServicos.services;

import com.alangodoy.studioApp.business.prestacoesServicos.converters.receita.DespesaConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita.DespesaRequestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.CategoriaResumo;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.DespesaResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.MonetaryConverter;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.CategoriaDespesa;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro.Despesa;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.financeiro.CategoriaDespesaRepository;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.financeiro.DespesaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DespesaService {

    private final DespesaRepository despesaServiceRepository;
    private final CategoriaDespesaRepository categoriaDespesasRepository;
    private final DespesaConverter despesasServicoConverter;



    @Transactional
    public DespesaResponseDTO criarDespesa(DespesaRequestDTO despesaDTO) {
        Despesa despesa = new Despesa();
        despesa.setDescricao(despesaDTO.getDescricao());
        despesa.setValor(despesaDTO.getValor());
        despesa.setData(despesaDTO.getData());


        CategoriaDespesa categoria = categoriaDespesasRepository.findById(despesaDTO.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        despesa.setCategoria(categoria);

        despesa = despesaServiceRepository.save(despesa);
        return despesasServicoConverter.toDTO(despesa);
    }

    public DespesaResponseDTO getbyId(Long id) {
        Despesa despesa = despesaServiceRepository
                                .findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("despesa nao encontrada"));
        return despesasServicoConverter.toDTO(despesa);
    }

    public List<DespesaResponseDTO> listarTodas() {
        return despesaServiceRepository.findAll().stream()
                .map(despesasServicoConverter::toDTO)
                .toList();
    }


    public List<DespesaResponseDTO> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return despesaServiceRepository.findByDataBetween(inicio, fim).stream()
                .map(despesasServicoConverter::toDTO)
                .toList();
    }

    public List<DespesaResponseDTO> listarPorCategoria(Long categoriaId) {
        return despesaServiceRepository.findByCategoriaId(categoriaId).stream()
                .map(despesasServicoConverter::toDTO)
                .toList();
    }

    public List<DespesaResponseDTO> listarPorCategoriaEPeriodo(Long categoriaId, LocalDate inicio, LocalDate fim) {
        return despesaServiceRepository.findByCategoriaAndPeriodo(categoriaId, inicio, fim).stream()
                .map(despesasServicoConverter::toDTO)
                .toList();
    }


    public BigDecimal calcularTotalPorCategoria(Long categoriaId, LocalDate inicio, LocalDate fim) {
        BigDecimal total = despesaServiceRepository.sumValorByCategoriaAndPeriodo(categoriaId, inicio, fim);
        return total != null ? total : BigDecimal.ZERO;
    }

    public List<CategoriaResumo> calcularTotalPorTodasCategorias(LocalDate inicio, LocalDate fim) {
        return categoriaDespesasRepository.findAll()
                .stream()
                .map(categoria -> {
                    BigDecimal total = despesaServiceRepository.sumValorByCategoriaAndPeriodo(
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

        despesaServiceRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Despesa inexistente"));

        despesaServiceRepository.deleteById(id);


    }

    public BigDecimal calcularTotalDespesasPeriodo(LocalDate inicio, LocalDate fim) {
        // Busca todas as despesas no período
        List<Despesa> despesas = despesaServiceRepository.findByDataBetween(inicio, fim);

        // Soma os valores de todas as despesas
        BigDecimal total = despesas.stream()
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total;
    }

    public BigDecimal calcularTotalDespesas(List<DespesaResponseDTO> despesas) {

        if (despesas == null || despesas.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return despesas.stream()
                .map(DespesaResponseDTO::getValor)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }


    @Transactional
    public DespesaResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Despesa despesas = despesaServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (updates.containsKey("valor")) {
            Object valorObtido = updates.get("valor");
            try {

               BigDecimal despesaValor = MonetaryConverter.convertSafely(valorObtido);
                despesas.setValor(despesaValor);
                updates.remove("valor");
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Formato inválido para precoHora: " + valorObtido);
            }
        }

        try {
            EntityUpdate.updatePartialEntity(despesas, updates);
            return despesasServicoConverter.toDTO(despesaServiceRepository.save(despesas));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar categoria: " + e.getMessage());
        }
    }




}





