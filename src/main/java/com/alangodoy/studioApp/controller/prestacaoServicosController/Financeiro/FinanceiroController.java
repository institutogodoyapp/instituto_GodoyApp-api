package com.alangodoy.studioApp.controller.prestacaoServicosController.Financeiro;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.CategoriaServicoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.ReceitaResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.services.FinanceiroService;
import com.alangodoy.studioApp.business.prestacoesServicos.services.PedidoService;
import com.alangodoy.studioApp.infrastructure.exception.ConcurrencyException;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController

@RequiredArgsConstructor
@RequestMapping("/admin/servicos-musicais/receitaServico")
public class FinanceiroController {

    private final FinanceiroService service;
    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<ReceitaResponseDTO> calcularReceitaServicos(
            @RequestParam LocalDate inicio,
            @RequestParam  LocalDate fim) {
        return ResponseEntity.ok(service.calcularReceitaServico(inicio, fim));
    }

    @GetMapping("/periodo")
    public ResponseEntity<BigDecimal> receitaPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.calcularReceitaPeriodo(inicio, fim));
    }

    @GetMapping("/receita-do-mes")
    public ReceitaResponseDTO getReceitaPorPeriodo(){
        LocalDate dataAtual = LocalDate.now();
        int ano = dataAtual.getYear();
        int mes = dataAtual.getMonthValue();


        return service.consultarReceitaDoMes(ano, mes);
    }



    @GetMapping("/receita-por-servico")
    public ResponseEntity<List<Map<String, Object>>> receitaPorTipoServico() {
        try {
            Map<CategoriaServicoResponseDTO, BigDecimal> resultado = service.calcularReceitaPorTipoServico();

            if (resultado.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            // Transforma o Map em uma lista de objetos para melhor resposta JSON
            List<Map<String, Object>> response = resultado.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("categoria", entry.getKey());
                        item.put("receitaTotal", entry.getValue());
                        return item;
                    })
                    .toList();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
           throw new ConcurrencyException("Erro ao calcular receita por serviço: " + e.getMessage());
        }
    }


    @GetMapping("/mensal/{ano}/{mes}")
    public ResponseEntity<ReceitaResponseDTO> getReceitaDoMesLoja(
            @PathVariable int ano,
            @PathVariable int mes) {
        return ResponseEntity.ok(service.consultarReceitaDoMes(ano, mes));
    }





}
