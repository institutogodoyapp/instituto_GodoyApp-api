package com.alangodoy.studioApp.controller.prestacaoServicosController.Financeiro;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.receita.DespesaRequestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.DespesaResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.services.DespesaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/servicos-musicais/despesasServico")
public class DespesaController {

    private final DespesaService despesaService;


    @PostMapping
    public DespesaResponseDTO criarDespesa(@RequestBody DespesaRequestDTO despesasDTO) {
        return despesaService.criarDespesa(despesasDTO);
    }

    @GetMapping
    public List<DespesaResponseDTO> listarTodasDespesas() {
        return despesaService.listarTodas();
    }

    @GetMapping("/{id}")
    public DespesaResponseDTO getDespesaPorId(@PathVariable Long id) {
        return despesaService.getbyId(id);
    }

    @GetMapping("/periodo")
    public List<DespesaResponseDTO> listarDespesasPorPeriodo(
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
        List<DespesaResponseDTO> despesas = despesaService.listarTodas();
        BigDecimal total = despesaService.calcularTotalDespesas(despesas);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/por-categoria/{categoriaId}")
    public List<DespesaResponseDTO> listarDespesasPorCategoria(@PathVariable Long categoriaId) {
        return despesaService.listarPorCategoria(categoriaId);
    }

    @GetMapping("/por-categoria-periodo")
    public List<DespesaResponseDTO> listarDespesasPorCategoriaEPeriodo(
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
    public ResponseEntity<DespesaResponseDTO> atualizarDespesasParcialmente(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(despesaService.atualizarParcialmente(id, updates));

    }


    @DeleteMapping("/{id}/deletar")
    public void removerDespesa(@PathVariable Long id) {
        despesaService.deletarDespesa(id);
    }
}
