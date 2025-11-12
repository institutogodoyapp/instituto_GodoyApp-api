package com.alangodoy.studioApp.business.loja.services;

import com.alangodoy.studioApp.business.loja.converter.ProdutoConverter;
import com.alangodoy.studioApp.business.loja.dto.in.FornecedorRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.in.ProdutoRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.out.FornecedorResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.MetricaDeEstoqueDTO;
import com.alangodoy.studioApp.business.loja.dto.out.ProdutoResponseDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.enums.loja.TipoMovimentacao;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Fornecedor;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.MovimentacaoEstoque;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Produto;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Specification.ProdutoFiltro;
import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Specification.ProdutoSpecification;
import com.alangodoy.studioApp.infrastructure.infraLoja.repository.FornecedorRepository;
import com.alangodoy.studioApp.infrastructure.infraLoja.repository.MovimentacaoEstoqueRepository;
import com.alangodoy.studioApp.infrastructure.infraLoja.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final ProdutoConverter produtoConverter;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final FornecedorRepository fornecedorRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodos() {
        return produtoRepository.findByAtivoTrue().stream()
                .map(produtoConverter::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodosComEstoque() {
        return produtoRepository.findByAtivoTrueAndWithEstoque().stream()
                .map(produtoConverter::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        Produto produto = produtoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ConflitException("Busca por id, Produto não encontrado ou inativo"));
        return produtoConverter.toDTO(produto);
    }

    @Transactional
    public ProdutoResponseDTO salvar(ProdutoRequestDTO dto) {
        try {
            Fornecedor fornecedor = buscarAtualizarFornecedor(dto.getFornecedorId());

            Produto produto = new Produto();
            produto.setNome(dto.getNome());
            produto.setDescricao(dto.getDescricao());
            produto.setSku(dto.getSku());
            produto.setCusto(dto.getCusto());
            produto.setPrecoVenda(dto.getPrecoVenda());
            produto.setQuantidadeEstoque(dto.getQuantidadeEstoque());
            produto.setEstoqueMinimo(dto.getEstoqueMinimo());
            produto.setAtivo(true);
            produto.setFornecedor(fornecedor);
            produto.setDataCadastro(LocalDate.now());


            produto = produtoRepository.save(produto);

            return produtoConverter.toDTO(produto);

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    public ProdutoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Produto produto = produtoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("aluno não encontrada"));

        if (updates.containsKey("nome")) {
            String novoNome = (String) updates.get("nome");
            if (!produto.getNome().equals(novoNome) && produtoRepository.existsByNome(novoNome)) {
                    throw new ConflitException("Já existe uma aluno com este nome");
                }
            }

        String idFornecedor = "fornecedorId";

        if (updates.containsKey(idFornecedor)) {
            Long fornecedorId = Long.valueOf(updates.get(idFornecedor).toString());
            Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
            produto.setFornecedor(fornecedor);
            updates.remove(idFornecedor);
        }

        try {
            EntityUpdate.updatePartialEntity(produto, updates);
            return produtoConverter.toDTO(produtoRepository.save(produto));
        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar produto: " + e.getMessage());
        }
    }

    @Transactional
    public void deletar(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ConflitException("Produto para deletar não encontrado"));

        if (!produto.isAtivo()) {
            throw new ConflitException("Produto já está inativo");
        }

        produto.setAtivo(false);
        produtoRepository.save(produto);
    }

    @Transactional
    public void adicionarEstoque(Long produtoId, Integer quantidade) {

        if (quantidade <= 0) {
            throw new ConflitException("Quantidade deve ser maior que zero");
        }

        Produto produto = produtoRepository.findByIdAndAtivoTrue(produtoId)
                .orElseThrow(() -> new ConflitException("Produto não encontrado ou inativo"));

        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + quantidade);
        produtoRepository.save(produto);

        registrarMovimentacao(produto, quantidade, TipoMovimentacao.ENTRADA);
    }

    @Transactional
    public void removerEstoque(Long produtoId, Integer quantidade) {

        if (quantidade <= 0) {
            throw new ConflitException("Quantidade deve ser maior que zero");
        }

        Produto produto = produtoRepository.findByIdAndAtivoTrue(produtoId)
                .orElseThrow(() -> new ConflitException("Produto não encontrado ou inativo"));

        if (produto.getQuantidadeEstoque() < quantidade) {
            throw new ConflitException("Quantidade em estoque insuficiente");
        }

        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
        produtoRepository.save(produto);

        registrarMovimentacao(produto, quantidade, TipoMovimentacao.SAIDA);
    }

    private void registrarMovimentacao(Produto produto, Integer quantidade, TipoMovimentacao tipo) {
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setProduto(produto);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setTipo(tipo);
        movimentacao.setData(LocalDateTime.now());
        movimentacaoRepository.save(movimentacao);
    }

    @Transactional
    public void reativarProduto(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ConflitException("Produto não encontrado"));

        if (produto.isAtivo()) {
            throw new ConflitException("Produto já está ativo");
        }

        produto.setAtivo(true);
        produtoRepository.save(produto);
    }

    @Transactional
    public ProdutoResponseDTO atualizarProduto(Long id, ProdutoRequestDTO produtoDTO) {
        Produto produtoExistente = produtoRepository.findById(id)
                .orElseThrow(() -> new ConflitException("Produto não encontrado com ID: " + id));

        produtoExistente.setNome(produtoDTO.getNome());
        produtoExistente.setDescricao(produtoDTO.getDescricao());
        produtoExistente.setPrecoVenda(produtoDTO.getPrecoVenda());
        produtoExistente.setCusto(produtoDTO.getCusto());

        produtoRepository.save(produtoExistente);
        return produtoConverter.toDTO(produtoExistente);
    }

    public List<ProdutoResponseDTO> pesquisarProdutos(ProdutoFiltro filtro) {
        Specification<Produto> spec = Specification.where(null);

        if (filtro.getNome() != null && !filtro.getNome().isEmpty()) {
            spec = spec.and(ProdutoSpecification.comNomeSemelhante(filtro.getNome()));
        }

        if (filtro.getPrecoMin() != null) {
            spec = spec.and(ProdutoSpecification.comPrecoVendaMaiorQue(filtro.getPrecoMin()));
        }

        if (filtro.getPrecoMax() != null) {
            spec = spec.and(ProdutoSpecification.comPrecoVendaMenorQue(filtro.getPrecoMax()));
        }

        if (filtro.getComEstoque() != null && filtro.getComEstoque()) {
            spec = spec.and(ProdutoSpecification.comEstoqueDisponivel());
        }

        return produtoRepository.findAll(spec).stream()
                .map(produtoConverter::toDTO)
                .toList();
    }

    public FornecedorResponseDTO cadastrarFornecedor(FornecedorRequestDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.getNome());
        fornecedor.setProdutosEmEstoque(dto.getProdutosEmEstoque() == null ? dto.getProdutosEmEstoque() : 0);

        Fornecedor fornecedorSalvo = fornecedorRepository.save(fornecedor);
        return produtoConverter.toFornecedorDTO(fornecedorSalvo);
    }

    public List<FornecedorResponseDTO> listarFornecedores() {
        return fornecedorRepository.findAll().stream()
                .map(produtoConverter::toFornecedorDTO)
                .toList();
    }

    private Fornecedor buscarAtualizarFornecedor(Long fornecedorId) {
        Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento não encontrado"));
        fornecedor.incrementarQuantidadeProdutosEmEstoque();
        return fornecedorRepository.save(fornecedor);
    }

    public MetricaDeEstoqueDTO getMetricaDeEstoque() {
        return produtoRepository.findMetricasEstoque();
    }

    @Transactional
    public FornecedorResponseDTO atualizarFornecedor(Long id, FornecedorRequestDTO fornecedorDTO) {


        Fornecedor fornecedorExistente = fornecedorRepository.findById(id)
                .orElseThrow(() -> new ConflitException("Produto não encontrado com ID: " + id));

        fornecedorExistente.setId(id);
        fornecedorExistente.setNome(fornecedorDTO.getNome());


        fornecedorRepository.save(fornecedorExistente);
        return produtoConverter.toFornecedorDTO(fornecedorExistente);
    }

    @Transactional
    public void deletarFornecedor(Long id) {
         fornecedorRepository.findById(id)
                .orElseThrow(() -> new ConflitException("Produto não encontrado"));

        fornecedorRepository.deleteById(id);
    }
}