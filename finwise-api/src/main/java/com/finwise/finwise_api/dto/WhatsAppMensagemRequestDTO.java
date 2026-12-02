package com.finwise.finwise_api.dto;

import jakarta.validation.constraints.NotBlank;

public record WhatsAppMensagemRequestDTO(
        @NotBlank(message = "Número de origem é obrigatório") String numeroOrigem,
        @NotBlank(message = "Mensagem é obrigatória") String mensagem
) {}