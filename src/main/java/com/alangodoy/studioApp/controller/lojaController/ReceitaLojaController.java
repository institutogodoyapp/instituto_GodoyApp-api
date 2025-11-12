package com.alangodoy.studioApp.controller.lojaController;

import com.alangodoy.studioApp.business.loja.dto.out.ReceitaMensalDTO;
import com.alangodoy.studioApp.business.loja.dto.out.ReceitaResponseDTO;
import com.alangodoy.studioApp.business.loja.services.ReceitaLojaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

// ReceitaController.java
@RestController
@RequestMapping("/admin/loja/receita")
@RequiredArgsConstructor
public class ReceitaLojaController {

    private final ReceitaLojaService receitaService;

    @GetMapping
    public ResponseEntity<ReceitaResponseDTO> calcularReceitaLoja(
            @RequestParam  LocalDate inicio,
            @RequestParam  LocalDate fim) {
        return ResponseEntity.ok(receitaService.calcularReceita(inicio, fim));
    }

    @GetMapping("/receita-do-mes")
    public ReceitaResponseDTO getReceitaPorPeriodo(){
        LocalDate dataAtual = LocalDate.now();
        int ano = dataAtual.getYear();
        int mes = dataAtual.getMonthValue();

        return  receitaService.consultarReceitaMes(ano, mes);
    }

    @GetMapping("/mensal/{ano}")
    public ResponseEntity<List<ReceitaMensalDTO>> calcularReceitaMensalLoja(
            @PathVariable int ano) {
        List<ReceitaMensalDTO> receitas = receitaService.calcularReceitaMensal(ano);

        if (receitas.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList()); // Retorna 200 com lista vazia
        }

        return ResponseEntity.ok(receitas);
    }

    @GetMapping("/mensal/{ano}/{mes}")
    public ResponseEntity<ReceitaResponseDTO> getReceitaDoMesLoja(
            @PathVariable int ano,
            @PathVariable int mes) {
        return ResponseEntity.ok(receitaService.consultarReceitaDoMes(ano, mes));
    }

}
