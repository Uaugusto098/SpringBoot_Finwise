package com.finwise.finwise_api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoRequestDTO(
        @NotNull Long usuarioId,
        @NotNull Long categoriaId,
        @NotNull @Positive(message = "O valor deve ser maior que zero") BigDecimal valor,
        @NotNull LocalDate data,
        @Size(max = 255) String descricao,
        @NotNull LocalDate dataVencimento,
        @NotNull Boolean pago
) {}