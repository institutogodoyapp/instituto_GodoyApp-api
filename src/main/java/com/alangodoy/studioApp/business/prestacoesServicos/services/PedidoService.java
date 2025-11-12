package com.alangodoy.studioApp.business.prestacoesServicos.services;


import com.alangodoy.studioApp.business.prestacoesServicos.converters.PedidoConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.ItemPedidoResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.in.PedidoResquestDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ClienteResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.MetricasServicosDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.PedidoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.ReceitaServicoDTO;
import com.alangodoy.studioApp.infrastructure.EntityUpdate;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Cliente;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ItemPedido;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Pedido;
import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.ServicoMusical;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.ClienteRepository;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.PedidoRepository;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.ServicoMusicalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {


    private final PedidoConverter converter;
    private final ClienteRepository clienteRepository;
    private final ServicoMusicalRepository servicoRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoResponseDTO criarPedido(PedidoResquestDTO dto) {
        Pedido pedido = new Pedido();
        ClienteResponseDTO dtoCliente = new ClienteResponseDTO();
        Cliente cliente = clienteRepository.findById(dto.getClienteId()).
                orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));


        pedido.setNumeroPedido(gerarNumeroPedido());
        pedido.setCliente(cliente);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.AGENDADO);
        pedido.setDataEntrega(dto.getDataEntrega());
        pedido.setPrevisaoEntrega(dto.getPrevisaoEntrega());
        pedido.setObservacao(dto.getObservacao());
        // Variável para calcular o valor total
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemPedidoResquestDTO itemDto : dto.getItens()) {
            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);

            if (itemDto.getServicoId() != null) {
                item.setServico(servicoRepository.findById(itemDto.getServicoId())
                        .orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado")));

                BigDecimal precoUnitario = item.getServico().getPrecoHora();

                item.setPrecoUnitario(precoUnitario);

                BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDto.getQuantidade()));

                // Soma ao valor total do pedido
                valorTotal = valorTotal.add(subtotal);

            }

            item.setQuantidade(itemDto.getQuantidade());
            pedido.getItens().add(item);
            pedido.setValorTotal(valorTotal);


        }

        return converter.toDTO(pedidoRepository.save(pedido));
    }

    public MetricasServicosDTO getMetricasServicoAnoAtual() {
        // Primeiro dia do ano atual
        LocalDateTime primeiroDiaAno = LocalDateTime.of(
                LocalDate.now().getYear(), 1, 1, 0, 0, 0
        );

        // Último dia do mês atual (final do dia)
        LocalDateTime ultimoDiaMes = LocalDateTime.of(
                LocalDate.now().getYear(),
                LocalDate.now().getMonth(),
                LocalDate.now().getMonth().length(LocalDate.now().isLeapYear()),
                23, 59, 59
        );
        return pedidoRepository.findMetricasServico(primeiroDiaAno, ultimoDiaMes);
    }



    public PedidoResponseDTO atualizarStatus(Long id, StatusPedido status) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
        pedido.setStatus(status);
        if (pedido.getStatus().equals(StatusPedido.ENTREGUE)) {
            pedido.setDataEntrega(LocalDate.now());
        }

        return converter.toDTO(pedidoRepository.save(pedido));
    }

    public List<PedidoResponseDTO> listarTodos() {
        List<Pedido> pedidos = pedidoRepository.findAllWithClienteAndAtivoTrue();
        log.info("Pedidos: {}", pedidos);
        return pedidos.stream()
                .map(converter::toDTO)
                .collect(Collectors.toList());
    }

    public PedidoResponseDTO listarPorId(Long id) {

        Pedido pedido = pedidoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido nao encontrado"));
        return converter.toDTO(pedido);
    }

    public List<PedidoResponseDTO> buscarPedidosPorClienteIdEStatus(Long clienteId) {
       clienteRepository.findById(clienteId).orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrador"));
        StatusPedido statusPedido = StatusPedido.ENTREGUE;
        List<Pedido> pedidos = pedidoRepository.findByClienteIdAndStatus(clienteId, statusPedido);

        return pedidos.stream()
                .map(converter::toDTO)
                .toList();
    }

public Integer getPedidosRealizados(Long clienteId) {
        Integer count = pedidoRepository.countByClienteId(clienteId);
        if (count != null) {
            return count;
        }
        return 0;

}


    public void deletar(Long id) {
        Pedido pedido = pedidoRepository
                 .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido Não Encontrado"));
       pedido.setAtivo(false);

    }

    @Transactional
    public PedidoResponseDTO atualizarParcialmente(Long id, Map<String, Object> updates) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));

        // Remover campos que NÃO podem ser editados
        updates.remove("itens");
        updates.remove("numeroPedido");
        updates.remove("dataPedido");
        updates.remove("clienteId");
        updates.remove("valorTotal");

        // Converter campos específicos manualmente
        if (updates.containsKey("previsaoEntrega")) {
            Object previsao = updates.get("previsaoEntrega");
            if (previsao instanceof String) {
                try {
                    LocalDate previsaoEntrega = LocalDate.parse((String) previsao);
                    pedido.setPrevisaoEntrega(previsaoEntrega);
                    updates.remove("previsaoEntrega"); // Remove para não processar duas vezes
                } catch (Exception e) {
                    throw new IllegalArgumentException("Formato de data inválido: " + previsao);
                }
            }
        }

        if (updates.containsKey("observacao")) {
            Object observacao = updates.get("observacao");
            if (observacao instanceof String) {
                pedido.setObservacao((String) observacao);
                updates.remove("observacao");
            }
        }

        log.info("Previsão Entrega após conversão: {}", pedido.getPrevisaoEntrega());
        log.info("Observação após conversão: {}", pedido.getObservacao());

        // Se sobraram outros campos permitidos, processa normalmente
        try {
            if (!updates.isEmpty()) {
                EntityUpdate.updatePartialEntity(pedido, updates);
            }

            Pedido pedidoAtualizado = pedidoRepository.save(pedido);
            return converter.toDTO(pedidoAtualizado);

        } catch (IllegalAccessException e) {
            throw new ConflitException("Erro ao atualizar pedido: " + e.getMessage());
        }
    }


    private String gerarNumeroPedido() {
        String data = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyy"));
        String random = String.valueOf((int) (Math.random() * 9000) + 1000); // 1000-9999
        String numeroPedido = "PED" + data + random;

       return numeroPedido;
    }



}
