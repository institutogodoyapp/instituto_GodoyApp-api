package com.alangodoy.studioApp.controller.escolaController;

import com.alangodoy.studioApp.business.escola.dto.out.receita.ReceitaEscolaResponseDTO;
import com.alangodoy.studioApp.business.escola.services.ReceitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("admin/escola-musica/receita")
public class ReceitaEscolaController {

    private final ReceitaService receitaService;

    @GetMapping
    public ResponseEntity<ReceitaEscolaResponseDTO> calcularReceitaEscola(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(receitaService.calcularReceita(inicio, fim));
    }

    @GetMapping("pagas")
    public ResponseEntity<Long> contarPagasEscola(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(receitaService.contarMensalidadesPagas(inicio, fim));
    }

    @GetMapping("/receita-do-mes")
    public ReceitaEscolaResponseDTO getReceitaPorPeriodo(){
        LocalDate dataAtual = LocalDate.now();
        int ano = dataAtual.getYear();
        int mes = dataAtual.getMonthValue();

        return receitaService.consultarReceitaDoMes(ano, mes);
    }

    @GetMapping("/receita-mes")
    public ReceitaEscolaResponseDTO getReceitaPorMes(
        @RequestParam int ano,
        @RequestParam int mes){
        return receitaService.consultarReceitaDoMes(ano, mes);
    }


    @GetMapping("nao-pagas")
    public ResponseEntity<Long> contarNaoPagasEscola(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(receitaService.contarMensalidadesAbertas(inicio, fim));
    }
}
