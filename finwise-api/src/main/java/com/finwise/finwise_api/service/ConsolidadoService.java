package com.finwise.finwise_api.service;

import com.finwise.finwise_api.dto.DashboardResponseDTO;
import com.finwise.finwise_api.dto.DashboardResponseDTO.DespesaPorCategoriaDTO;
import com.finwise.finwise_api.dto.DashboardResponseDTO.ResumoMensalDTO;
import com.finwise.finwise_api.entity.ConsolidadoFinanceiro;
import com.finwise.finwise_api.entity.Transacao;
import com.finwise.finwise_api.entity.Usuario;
import com.finwise.finwise_api.repository.ConsolidadoFinanceiroRepository;
import com.finwise.finwise_api.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsolidadoService {

    private final ConsolidadoFinanceiroRepository consolidadoRepository;
    private final TransacaoRepository transacaoRepository;

    public ConsolidadoService(ConsolidadoFinanceiroRepository consolidadoRepository,
                              TransacaoRepository transacaoRepository) {
        this.consolidadoRepository = consolidadoRepository;
        this.transacaoRepository = transacaoRepository;
    }

    @Transactional
    public void recalcularMes(Usuario usuario, LocalDate dataReferencia) {
        LocalDate competencia = dataReferencia.withDayOfMonth(1); // exige dia 1 no PostgreSQL
        LocalDate fimMes = dataReferencia.withDayOfMonth(dataReferencia.lengthOfMonth());

        List<Transacao> transacoes = transacaoRepository
                .findByUsuarioIdAndDataBetween(usuario.getId(), competencia, fimMes);

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalGastos = BigDecimal.ZERO;
        BigDecimal entradasRecebidas = BigDecimal.ZERO;
        BigDecimal gastosPagos = BigDecimal.ZERO;

        for (Transacao t : transacoes) {
            if ("ENTRADA".equals(t.getTipo())) {
                totalEntradas = totalEntradas.add(t.getValor());
                if (Boolean.TRUE.equals(t.getRecebido())) {
                    entradasRecebidas = entradasRecebidas.add(t.getValor());
                }
            } else if ("GASTO".equals(t.getTipo())) {
                totalGastos = totalGastos.add(t.getValor());
                if (Boolean.TRUE.equals(t.getPago())) {
                    gastosPagos = gastosPagos.add(t.getValor());
                }
            }
        }

        ConsolidadoFinanceiro consolidado = consolidadoRepository
                .findByUsuarioIdAndCompetencia(usuario.getId(), competencia)
                .orElseGet(() -> {
                    ConsolidadoFinanceiro novo = new ConsolidadoFinanceiro();
                    novo.setUsuario(usuario);
                    novo.setCompetencia(competencia);
                    return novo;
                });

        consolidado.setTotalEntradas(totalEntradas);
        consolidado.setTotalGastos(totalGastos);
        consolidado.setSaldoAtual(entradasRecebidas.subtract(gastosPagos));
        consolidado.setSaldoProjetado(totalEntradas.subtract(totalGastos));
        consolidado.setAtualizadoEm(OffsetDateTime.now());

        consolidadoRepository.save(consolidado);
    }

    public DashboardResponseDTO montarDashboard(Long usuarioId, int ano, int mes) {
        LocalDate competencia = LocalDate.of(ano, mes, 1);
        LocalDate fimMes = competencia.withDayOfMonth(competencia.lengthOfMonth());

        ConsolidadoFinanceiro atual = consolidadoRepository
                .findByUsuarioIdAndCompetencia(usuarioId, competencia)
                .orElse(null);

        BigDecimal saldoAtual = atual != null ? atual.getSaldoAtual() : BigDecimal.ZERO;
        BigDecimal saldoProjetado = atual != null ? atual.getSaldoProjetado() : BigDecimal.ZERO;
        BigDecimal totalEntradas = atual != null ? atual.getTotalEntradas() : BigDecimal.ZERO;
        BigDecimal totalGastos = atual != null ? atual.getTotalGastos() : BigDecimal.ZERO;

        // Agrupa os gastos do mês por categoria (para o card "Despesas por categoria")
        Map<String, BigDecimal> gastosPorCat = transacaoRepository
                .findByUsuarioIdAndDataBetween(usuarioId, competencia, fimMes)
                .stream()
                .filter(t -> "GASTO".equals(t.getTipo()))
                .collect(Collectors.groupingBy(
                        t -> t.getCategoria().getDescricao(),
                        Collectors.reducing(BigDecimal.ZERO, Transacao::getValor, BigDecimal::add)
                ));

        List<DespesaPorCategoriaDTO> despesasPorCategoria = gastosPorCat.entrySet().stream()
                .map(e -> new DespesaPorCategoriaDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DespesaPorCategoriaDTO::total).reversed())
                .toList();

        // Histórico dos últimos 6 meses (para o gráfico de barras)
        LocalDate seisMesesAtras = competencia.minusMonths(5);
        List<ResumoMensalDTO> historico = consolidadoRepository
                .findByUsuarioIdAndCompetenciaBetweenOrderByCompetenciaAsc(usuarioId, seisMesesAtras, competencia)
                .stream()
                .map(c -> new ResumoMensalDTO(c.getCompetencia(), c.getTotalEntradas(), c.getTotalGastos()))
                .toList();

        return new DashboardResponseDTO(
                competencia, saldoAtual, saldoProjetado, totalEntradas, totalGastos,
                despesasPorCategoria, historico
        );
    }
}