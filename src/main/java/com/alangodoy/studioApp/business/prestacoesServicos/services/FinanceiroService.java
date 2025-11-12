package com.alangodoy.studioApp.business.prestacoesServicos.services;

import com.alangodoy.studioApp.business.prestacoesServicos.converters.CategoriaServicoConverter;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.CategoriaServicoResponseDTO;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.CategoriaResumo;
import com.alangodoy.studioApp.business.prestacoesServicos.dtos.out.receita.ReceitaResponseDTO;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.DataInvalidaException;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.Pedido;
import com.alangodoy.studioApp.infrastructure.enums.prestacaoServicos.StatusPedido;
import com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinanceiroService {
    private final PedidoRepository pedidoRepository;
    private final CategoriaServicoConverter converter;
    private final DespesaService despesasServicoService;
    private final CategoriaDespesaService categoriaDespesaService;


    /**
     * Calcula a receita total de todos os pedidos não cancelados
     *
     * @return Valor total da receita
     */
    public BigDecimal calcularReceitaTotal() {
        return pedidoRepository.findAll().stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .map(this::calcularTotalPedido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public ReceitaResponseDTO calcularReceitaServico(LocalDate inicio, LocalDate fim) {
        log.info("estou aqui, inicionafunçap: {}, fim: {}", inicio,  fim);
        // Busca pedidos no período

        LocalDateTime inicioDateTime = inicio.atStartOfDay(); // 00:00:00
        LocalDateTime fimDateTime = fim.atTime(23, 59, 59);   // 23:59:59

     pedidoRepository.findByDataPedidoBetween(inicio, fim);

        log.info("estou aqui, pedidos: {}, fim: {}", inicio,  fim);
        // Calcula receita total (considerando apenas pedidos concluídos)
        BigDecimal receitaTotal = pedidoRepository.sumValorTotalByStatusAndPeriodo(StatusPedido.ENTREGUE, inicio, fim);
        if (receitaTotal == null) {
            receitaTotal = BigDecimal.ZERO;
        }

        log.info("estou aqui, receita: {}", receitaTotal);

        // Calcula despesas no período
        BigDecimal custoTotal = despesasServicoService.calcularTotalDespesasPeriodo(inicio, fim);
        log.info("estou aqui, custo: {}", custoTotal);

        List<CategoriaResumo> categoria = despesasServicoService.calcularTotalPorTodasCategorias(inicio, fim);
        // Calcula lucro
        BigDecimal lucroTotal = receitaTotal.subtract(custoTotal);
        log.info("estou aqui, lucro: {}", lucroTotal);

        // Conta pedidos concluídos no período
        Integer pedidosConcluidos = pedidoRepository.countByStatusAndDataPedidoBetween(StatusPedido.ENTREGUE, inicioDateTime, fimDateTime);
        log.info("estou aqui, pedidos: {}", pedidosConcluidos);

        // Cria e retorna o DTO usando o padrão Builder
        return ReceitaResponseDTO.builder()
                .receitaTotal(receitaTotal)
                .custoTotal(custoTotal)
                .lucroTotal(lucroTotal)
                .dataInicio(inicio)
                .dataFim(fim)
                .pedidosConcluidos(pedidosConcluidos)
                .despesaPorCategoria(categoria)
                .build();
    }

    public ReceitaResponseDTO consultarReceitaDoMes(int ano, int mes) {

log.info("cheguei");
        // Validação do ano
        if (ano < 2000 || ano > LocalDate.now().getYear() + 1) {
            throw new ConflitException("Ano inválido");
        }
        // Validação do mês
        if (mes < 1 || mes > 12) {
            throw new ConflitException("Mês inválido. Deve ser entre 1 e 12");
        }

        // Define o intervalo do mês (do dia 1 ao último dia)
        LocalDate inicioMes = LocalDate.of(ano, mes, 1);
        log.info("estou aqui: {}", inicioMes);
        LocalDate fimMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());
        log.info("estou aqui, inicio: {}, fim: {}", inicioMes,  fimMes);
        // Calcula a receita para o mês
        ReceitaResponseDTO receita = calcularReceitaServico(inicioMes, fimMes);

        // Retorna o DTO com os resultados
        return receita;

    }


    /**
     * Calcula a receita em um período específico
     *
     * @param inicio Data de início do período
     * @param fim    Data final do período
     * @return Valor total da receita no período
     * @throws DataInvalidaException Se as datas forem inválidas
     */
    public BigDecimal calcularReceitaPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        validarDatas(inicio, fim);

        return pedidoRepository.findByDataPedidoBetween(inicio, fim).stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .map(this::calcularTotalPedido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcula a receita agrupada por tipo de serviço
     *
     * @return Mapa com tipo de serviço como chave e valor total como valor
     */
    public Map<CategoriaServicoResponseDTO, BigDecimal> calcularReceitaPorTipoServico() {
        List<Pedido> pedidos = pedidoRepository.findAll();

        return pedidos.stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .flatMap(pedido -> pedido.getItens().stream())
                .collect(Collectors.groupingBy(
                        item -> converter.toDTO(item.getServico().getCategoria()),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())),
                                BigDecimal::add
                        )
                ));
    }



    /**
     * Valida se as datas para consulta são válidas
     *
     * @param inicio Data de início
     * @param fim    Data final
     * @throws DataInvalidaException Se alguma validação falhar
     */
    private void validarDatas(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null) {
            throw new DataInvalidaException("Data de início não pode ser nula");
        }

        if (fim == null) {
            throw new DataInvalidaException("Data final não pode ser nula");
        }

        if (fim.isBefore(inicio)) {
            throw new DataInvalidaException("Data final deve ser posterior à data de início");
        }

        LocalDateTime agora = LocalDateTime.now();
        if (inicio.isAfter(agora)) {
            throw new DataInvalidaException("Data de início não pode ser no futuro");
        }

        if (fim.isAfter(agora)) {
            throw new DataInvalidaException("Data final não pode ser no futuro");
        }
    }

    /**
     * Calcula o valor total de um pedido individual
     *
     * @param pedido Pedido a ser calculado
     * @return Valor total do pedido
     */
    private BigDecimal calcularTotalPedido(Pedido pedido) {
        return pedido.getItens().stream()
                .map(item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcula a média de valor dos pedidos
     *
     * @return Média de valor dos pedidos não cancelados
     */
    public BigDecimal calcularMediaPedidos() {
        long totalPedidos = pedidoRepository.countByStatusNot(StatusPedido.CANCELADO);

        if (totalPedidos == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal receitaTotal = calcularReceitaTotal();
        return receitaTotal.divide(BigDecimal.valueOf(totalPedidos), 2, BigDecimal.ROUND_HALF_UP);
    }

}
