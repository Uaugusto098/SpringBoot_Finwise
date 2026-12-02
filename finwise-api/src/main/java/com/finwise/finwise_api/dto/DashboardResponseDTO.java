package com.finwise.finwise_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardResponseDTO(
        LocalDate competencia,
        BigDecimal saldoAtual,
        BigDecimal saldoProjetado,
        BigDecimal totalEntradas,
        BigDecimal totalGastos,
        List<DespesaPorCategoriaDTO> despesasPorCategoria,
        List<ResumoMensalDTO> ultimosSeisMeses
) {
    public record DespesaPorCategoriaDTO(String categoria, BigDecimal total) {}
    public record ResumoMensalDTO(LocalDate competencia, BigDecimal totalEntradas, BigDecimal totalGastos) {}
}