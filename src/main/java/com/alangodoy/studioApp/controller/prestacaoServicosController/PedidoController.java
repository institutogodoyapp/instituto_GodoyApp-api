package com.alangodoy.studioApp.controller.prestacaoServicosController;

import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.PedidoResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.MetricasServicosDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.PedidoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.services.PedidoService;
import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController

@RequiredArgsConstructor
@RequestMapping("/admin/servicos-musicais/pedido")
public class PedidoController {
    private final PedidoService service;

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> criarPedido(@Valid @RequestBody PedidoResquestDTO dto) {
        PedidoResponseDTO pedidoCriado = service.criarPedido(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoCriado);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatusPedido(
            @PathVariable Long id, @RequestParam StatusPedido status) {
        return ResponseEntity.ok(service.atualizarStatus(id, status));
    }

    @GetMapping("/metricasServico")
    public ResponseEntity<MetricasServicosDTO> getMetricasServico() {
        return ResponseEntity.ok(service.getMetricasServicoAnoAtual());
    }


    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarTodosPedidos() {
        List<PedidoResponseDTO> pedidos = service.listarTodos();
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> listarPorId( @PathVariable Long id) {
        PedidoResponseDTO pedidos = service.listarPorId(id);
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/cliente/{clienteId}/status")
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidosPorClienteIdEStatus(@PathVariable Long clienteId) {
        List<PedidoResponseDTO> pedidos = service.buscarPedidosPorClienteIdEStatus(clienteId);
        return ResponseEntity.ok(pedidos);
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPedido(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/parcial")
    public ResponseEntity<PedidoResponseDTO> atualizarPedidoParcialmente(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(service.atualizarParcialmente(id, updates));
    }


}
