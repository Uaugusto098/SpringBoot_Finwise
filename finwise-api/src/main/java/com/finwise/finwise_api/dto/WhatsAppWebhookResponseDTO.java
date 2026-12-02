package com.finwise.finwise_api.dto;

public record WhatsAppWebhookResponseDTO(
        Long interacaoId,
        boolean processada,
        String respostaChatbot
) {}