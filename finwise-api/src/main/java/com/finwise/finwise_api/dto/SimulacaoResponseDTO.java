package com.finwise.finwise_api.dto;

import com.finwise.finwise_api.entity.SimulacaoInvestimento;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SimulacaoResponseDTO(
        Long id,
        BigDecimal aporteInicial,
        BigDecimal aporteMensal,
        BigDecimal taxaDeJurosMensal,
        Integer prazoMeses,
        BigDecimal montanteProjetado,
        OffsetDateTime criadoEm
) {
    public static SimulacaoResponseDTO fromEntity(SimulacaoInvestimento s) {
        return new SimulacaoResponseDTO(
                s.getId(),
                s.getAporteInicial(),
                s.getAporteMensal(),
                s.getTaxaDeJurosMensal(),
                s.getPrazoMeses(),
                s.getMontanteProjetado(),
                s.getCriadoEm()
        );
    }
}