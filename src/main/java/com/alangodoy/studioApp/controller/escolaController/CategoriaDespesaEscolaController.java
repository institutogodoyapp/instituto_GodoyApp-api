package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.in.receita.CategoriaDespesasEscolaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaDespesasEscolaResponseDTO;
import com.alangodoy.studioApp.business.escola.services.CategoriaDespesasEscolaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/escola-musica/categoria")
@RequiredArgsConstructor
public class CategoriaDespesaEscolaController {

    private final CategoriaDespesasEscolaService categoriaService;


    @PostMapping
    public CategoriaDespesasEscolaResponseDTO criarCatDes(@RequestBody CategoriaDespesasEscolaRequestDTO categoriaDTO) {
        return categoriaService.criarCategoriaDespesa(categoriaDTO);
    }

    @PutMapping("/{id}")
    public CategoriaDespesasEscolaResponseDTO atualizarCategoriaDespesa(@PathVariable Long id, @RequestBody CategoriaDespesasEscolaRequestDTO categoriaDTO) {
        return categoriaService.atualizarCategoriaDespesa(id, categoriaDTO);
    }

    @GetMapping
    public List<CategoriaDespesasEscolaResponseDTO> listarTodasCatDespesas() {
        return categoriaService.listarTodasCategoriaDespesa();
    }

    @GetMapping("/{id}")
    public CategoriaDespesasEscolaResponseDTO buscarCatDespesaPorId(@PathVariable Long id) {
        return categoriaService.buscarCatDespesaPorId(id);
    }

    @DeleteMapping("/{id}")
    public void deletarCatDespesa(@PathVariable Long id) {
        categoriaService.deletarCategoriaDespesa(id);
    }

    @PatchMapping("/{id}/parcial")
    public ResponseEntity<CategoriaDespesasEscolaResponseDTO> atualizarParcialmenteCatDespesa(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(categoriaService.atualizarCatDespesaParcialmente(id, updates));

    }
}
