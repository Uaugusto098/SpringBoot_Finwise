package com.finwise.finwise_api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UsuarioRequestDTO(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 160)
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha,

        @Size(max = 20)
        String telefone,

        @PositiveOrZero(message = "Salário não pode ser negativo")
        BigDecimal salario
) {}