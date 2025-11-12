package com.alangodoy.studioApp.controller.lojaController;

import com.alangodoy.studioApp.business.loja.dto.in.VendaRequestDTO;
import com.alangodoy.studioApp.business.loja.dto.out.MetricasVendas;
import com.alangodoy.studioApp.business.loja.dto.out.VendaResponseDTO;
import com.alangodoy.studioApp.business.loja.dto.out.VendasMensalResponseDTO;
import com.alangodoy.studioApp.business.loja.services.VendaService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// VendaController.java
@RestController
@AllArgsConstructor
@RequestMapping("admin/loja/vendas")
public class VendaController {

    private VendaService vendaService;

    @PostMapping
    public ResponseEntity<VendaResponseDTO> realizarVenda(@RequestBody VendaRequestDTO vendaDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.realizarVenda(vendaDTO));
    }

    @GetMapping("/periodo")
    public ResponseEntity<List<VendaResponseDTO>> listarVendasPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(vendaService.listarVendasPorPeriodo(inicio, fim));
    }

    @GetMapping()
    public ResponseEntity<List<VendaResponseDTO>> listarVendas() {
        return ResponseEntity.ok(vendaService.listarVendas());
    }

    @GetMapping("/metricasVenda")
    public ResponseEntity<MetricasVendas> getMetricasEstoque() {
        return ResponseEntity.ok(vendaService.getMetricasVendasAnoAtual());
    }



    @GetMapping("/mensal/{ano}")
    public ResponseEntity<List<VendasMensalResponseDTO>> getVendasMensal(@PathVariable int ano) {
        return ResponseEntity.ok(vendaService.consultarQuantidadeVendasMensal(ano));
    }


}

