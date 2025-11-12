package com.alangodoy.studioApp.controller.prestacaoServicosController.Financeiro;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita.CategoriaDespesaRequestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.CategoriaDespesaResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.services.CategoriaDespesaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/servicos-musicais/categoriaServico")
@RequiredArgsConstructor
public class CategoriaDespesaController {

    private final CategoriaDespesaService categoriaService;


    @PostMapping
    public CategoriaDespesaResponseDTO criarCatDes(@RequestBody CategoriaDespesaRequestDTO categoriaDTO) {
        return categoriaService.criarCategoriaDespesa(categoriaDTO);
    }

    @PutMapping("/{id}")
    public CategoriaDespesaResponseDTO atualizarCategoriaDespesa(@PathVariable Long id, @RequestBody CategoriaDespesaRequestDTO categoriaDTO) {
        return categoriaService.atualizarCategoriaDespesa(id, categoriaDTO);
    }

    @GetMapping
    public List<CategoriaDespesaResponseDTO> listarTodasCatDespesas() {
        return categoriaService.listarTodasCategoriaDespesa();
    }

    @GetMapping("/{id}")
    public CategoriaDespesaResponseDTO buscarCatDespesaPorId(@PathVariable Long id) {
        return categoriaService.buscarCatDespesaPorId(id);
    }

    @DeleteMapping("/{id}")
    public void deletarCatDespesa(@PathVariable Long id) {
        categoriaService.deletarCategoriaDespesa(id);
    }

    @PatchMapping("/{id}/parcial")
    public ResponseEntity<CategoriaDespesaResponseDTO> atualizarParcialmenteCatDespesa(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(categoriaService.atualizarCatDespesaParcialmente(id, updates));

    }
}
