package com.finwise.finwise_api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SimulacaoRequestDTO(
        @NotNull Long usuarioId,
        @NotNull @PositiveOrZero(message = "Aporte inicial não pode ser negativo") BigDecimal aporteInicial,
        @NotNull @PositiveOrZero(message = "Aporte mensal não pode ser negativo") BigDecimal aporteMensal,
        @NotNull @PositiveOrZero(message = "Taxa de juros não pode ser negativa") BigDecimal taxaDeJurosMensal,
        @NotNull @Positive(message = "O prazo deve ser maior que zero") Integer prazoMeses
) {}