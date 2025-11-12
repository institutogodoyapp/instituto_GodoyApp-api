package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.in.receita.DespesasEscolaRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.receita.DespesasEscolaResponseDTO;
import com.alangodoy.studioApp.business.escola.services.DespesaEscolaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/escola-musica/despesas")
@RequiredArgsConstructor
public class DespesasEscolaController {
    private final DespesaEscolaService despesaService;


    @PostMapping
    public DespesasEscolaResponseDTO criarDespesa(@RequestBody DespesasEscolaRequestDTO despesasDTO) {
        return despesaService.criarDespesa(despesasDTO);
    }

    @GetMapping
    public List<DespesasEscolaResponseDTO> listarTodasDespesas() {
        return despesaService.listarTodas();
    }

    @GetMapping("/periodo")
    public List<DespesasEscolaResponseDTO> listarDespesasPorPeriodo(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return despesaService.listarPorPeriodo(inicio, fim);
    }

    @GetMapping("/total-periodo")
    public BigDecimal calcularTotalDespesasPeriodo(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return despesaService.calcularTotalDespesasPeriodo(inicio, fim);
    }


    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalDespesas() {
        List<DespesasEscolaResponseDTO> despesas = despesaService.listarTodas();
        BigDecimal total = despesaService.calcularTotalDespesas(despesas);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/por-categoria/{categoriaId}")
    public List<DespesasEscolaResponseDTO> listarDespesasPorCategoria(@PathVariable Long categoriaId) {
        return despesaService.listarPorCategoria(categoriaId);
    }

    @GetMapping("/por-categoria-periodo")
    public List<DespesasEscolaResponseDTO> listarDespesasPorCategoriaEPeriodo(
            @RequestParam Long categoriaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return despesaService.listarPorCategoriaEPeriodo(categoriaId, inicio, fim);
    }

    @GetMapping("/total-por-categoria")
    public BigDecimal calcularTotalDespesasPorCategoria(
            @RequestParam Long categoriaId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return despesaService.calcularTotalPorCategoria(categoriaId, inicio, fim);
    }

    @PatchMapping("/{id}/parcial")
    public ResponseEntity<DespesasEscolaResponseDTO> atualizarDespesasParcialmente(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(despesaService.atualizarParcialmente(id, updates));

    }


    @DeleteMapping("/{id}/deletar")
    public void removerDespesa(@PathVariable Long id) {
        despesaService.deletarDespesa(id);
    }
}
