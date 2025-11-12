package com.alangodoy.studioApp.business.prestacoesServicos.services;

import com.alangodoy.studioApp.business.prestacoesServicos.converters.CategoriaServicoConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.CategoriaServicoResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.CategoriaServicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.CategoriaServico;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.CategoriaServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServicoService {

    private final CategoriaServicoRepository repository;
    private final CategoriaServicoConverter converter;

    @Transactional
    public CategoriaServicoResponseDTO criar(CategoriaServicoResquestDTO dto) {
        if (repository.existsByNome(dto.getNome())) {
            throw new ConflitException("Já existe uma categoria com este nome");
        }

        CategoriaServico categoria = converter.toEntityFromCreate(dto);
        categoria.setDataCriacao(LocalDate.now());
        categoria.setAtivo(true);
        CategoriaServico categoriaSalva = repository.save(categoria);
        CategoriaServicoResponseDTO dtoResponse = converter.toDTO(categoriaSalva);
        dtoResponse.setServicosCount(servicoCount(dto.getId()));
        return dtoResponse;
    }

    @Transactional(readOnly = true)
    public List<CategoriaServicoResponseDTO> listarTodasAtivas() {
        List<Object[]> results = repository.findAllWithServicoFlag();

        return results.stream()
                .map(result -> {
                    CategoriaServico categoria = (CategoriaServico) result[0];

                    boolean temServico = (Boolean) result[1];
                    Integer servicos = servicoCount(categoria.getId());

                    CategoriaServicoResponseDTO dto = converter.toDTO(categoria);
                    dto.setServicosCount(servicos);
                    dto.setComServico(temServico);

                    return dto;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaServicoResponseDTO buscarPorId(Long id) {
        return repository.findById(id)
                .map(converter::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Erro ao buscar, Categoria não encontrada"));
    }

    @Transactional
    public void inativar(Long id) {
        CategoriaServico categoria = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Erro ao Deletar, Categoria não encontrada"));
        categoria.setAtivo(false);
        repository.save(categoria);
    }

    @Transactional
    public CategoriaServicoResponseDTO atualizar(Long id, CategoriaServicoResquestDTO dto) {
        CategoriaServico categoria = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Erro ao atualizar, Categoria não encontrada"));

        if (!categoria.getNome().equals(dto.getNome())) {
            if (repository.existsByNome(dto.getNome())) {
                throw new ConflitException("Já existe uma categoria com este nome");
            }
            categoria.setNome(dto.getNome());
        }

        categoria.setDescricao(dto.getDescricao());
        return converter.toDTO(repository.save(categoria));
    }

    private Integer servicoCount(Long categoriaId) {

       Integer countServices = repository.contarServicosPorCategoria(categoriaId);
       return countServices != null ? countServices : 0;

    }


}
