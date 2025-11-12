package com.alangodoy.studioApp.business.escola.services;

import com.alangodoy.studioApp.business.escola.dto.out.receita.CategoriaResumo;
import com.alangodoy.studioApp.business.escola.dto.out.receita.ReceitaEscolaResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import com.alangodoy.studioApp.infrastructure.exception.ConflitException;
import com.alangodoy.studioApp.infrastructure.exception.DataInvalidaException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.Mensalidade;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.MensalidadeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceitaService {

    private final MensalidadeRepository mensalidadeRepository;
    private final DespesaEscolaService despesaService;

    public ReceitaEscolaResponseDTO calcularReceita(LocalDate inicio, LocalDate fim) {
        // Busca mensalidades no período
        List<Mensalidade> mensalidades = mensalidadeRepository.findByDataVencimentoBetween(inicio, fim);

        // Calcula receita total (considerando apenas mensalidades pagas)
        BigDecimal receitaTotal = mensalidadeRepository.sumValorPagoByPeriodo(StatusMensalidade.PAGA, inicio, fim);
        if (receitaTotal == null) {
            receitaTotal = BigDecimal.ZERO;
        }

        // Calcula despesas no período
        BigDecimal custoTotal = despesaService.calcularTotalDespesasPeriodo(inicio, fim);

        // Calcula lucro
        BigDecimal lucroTotal = receitaTotal.subtract(custoTotal);

        List<CategoriaResumo> despesaPorCategoria = despesaService.calcularTotalPorTodasCategorias(inicio, fim);

        // Cria DTO com os resultados
        ReceitaEscolaResponseDTO receitaDTO = new ReceitaEscolaResponseDTO();
        receitaDTO.setReceitaTotal(receitaTotal.doubleValue());
        receitaDTO.setCustoTotal(custoTotal.doubleValue());
        receitaDTO.setLucroTotal(lucroTotal.doubleValue());
        receitaDTO.setDataInicio(inicio);
        receitaDTO.setDataFim(fim);
        receitaDTO.setDespesaPorCategoria(despesaPorCategoria);

        // Adiciona métricas adicionais
        receitaDTO.setTotalMensalidades(mensalidades.size());
        receitaDTO.setMensalidadesPagas(mensalidadeRepository.countMensalidadesPagasNoPeriodo(inicio, fim));
        receitaDTO.setMensalidadesPendentes(mensalidadeRepository.countMensalidadesPendentesNoPeriodo(inicio, fim));

        return receitaDTO;
    }


    public ReceitaEscolaResponseDTO consultarReceitaDoMes(int ano, int mes) {

        log.info("Consultando receita por mes de " + mes);
        log.info("Consultando receita por ano de " + ano);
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
        LocalDate fimMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());

        // Calcula a receita para o mês
        ReceitaEscolaResponseDTO receita = calcularReceita(inicioMes, fimMes);

        // Retorna o DTO com os resultados
        return receita;

    }

    public long contarMensalidadesPagas(LocalDate inicio, LocalDate fim) {
        return mensalidadeRepository.countByStatusAndDataPagamentoBetween(
                StatusMensalidade.PAGA, inicio, fim);
    }


    public long contarMensalidadesAbertas(LocalDate inicio, LocalDate fim) {
        return mensalidadeRepository.countByStatusAndDataPagamentoBetween(
                StatusMensalidade.ABERTA, inicio, fim);
    }





}

