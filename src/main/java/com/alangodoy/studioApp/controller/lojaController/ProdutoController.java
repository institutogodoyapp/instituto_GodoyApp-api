package com.alangodoy.studioApp.controller.lojaController;

import com.alangodoy.studioApp.business.loja.dto.in.FornecedorRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.in.ProdutoRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.out.FornecedorResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.MetricaDeEstoqueDTO;
import com.alangodoy.studioApp.business.loja.dto.out.ProdutoResponseDTO;
import com.alangodoy.studioApp.business.loja.services.ProdutoService;

import com.alangodoy.studioApp.infrastructure.infraLoja.entity.Specification.ProdutoFiltro;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ProdutoController.java
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/loja/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    @GetMapping
    public ResponseEntity<List<ProdutoResponseDTO>> listarTodosProdutos() {
        return ResponseEntity.ok(produtoService.listarTodos());
    }

    @GetMapping("/produtos-com-estoque")
    public ResponseEntity<List<ProdutoResponseDTO>> listarTodosProdutosComEstoque() {
        return ResponseEntity.ok(produtoService.listarTodosComEstoque());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarProdutosPorId(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> salvarProdutos(@RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.salvar(dto));
    }

    @PutMapping("/{id}/up")
    public ResponseEntity<ProdutoResponseDTO> atualizarProdutos(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(produtoService.atualizarParcialmente(id,  updates));
    }

    @DeleteMapping("/{id}/deletar")
    public ResponseEntity<Void> deletarProdutos(@PathVariable Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/metricasEstoque")
    public ResponseEntity<MetricaDeEstoqueDTO> getMetricasEstoque() {
        return ResponseEntity.ok(produtoService.getMetricaDeEstoque());
    }

    @PostMapping("/{id}/adicionar-estoque")
    public ResponseEntity<Void> adicionarEstoque(@PathVariable Long id, @RequestParam Integer quantidade) {
        produtoService.adicionarEstoque(id, quantidade);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/remover-estoque")
    public ResponseEntity<Void> removerEstoque(@PathVariable Long id, @RequestParam Integer quantidade) {
        produtoService.removerEstoque(id, quantidade);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizarProduto(
            @PathVariable Long id,
            @Validated @RequestBody ProdutoRequestDTO produtoDTO) {
        return ResponseEntity.ok(produtoService.atualizarProduto(id, produtoDTO));
    }

    @GetMapping("/pesquisar")
    public ResponseEntity<List<ProdutoResponseDTO>> pesquisarProdutos(
            @ModelAttribute ProdutoFiltro filtro) {
        return ResponseEntity.ok(produtoService.pesquisarProdutos(filtro));
    }

    @PostMapping("/fornecedor")
    public ResponseEntity<FornecedorResponseDTO> cadastrarFornecedor(@RequestBody FornecedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.cadastrarFornecedor(dto));
    }

    @GetMapping("/fornecedor")
    public ResponseEntity<List<FornecedorResponseDTO>> getVendasMensal() {
        return ResponseEntity.ok(produtoService.listarFornecedores());
    }

    @PutMapping("/{id}/up-fornecedor")
    public ResponseEntity<FornecedorResponseDTO> atualizarFornecedor(
            @PathVariable Long id,
            @Validated @RequestBody FornecedorRequestDTO fornecedorDTO) {
        return ResponseEntity.ok(produtoService.atualizarFornecedor(id, fornecedorDTO));
    }

    @DeleteMapping("/{id}/deletar-fornecedor")
    public ResponseEntity<Void> deletarFornecedor(@PathVariable Long id) {
        produtoService.deletarFornecedor(id);
        return ResponseEntity.noContent().build();
    }


}
