package com.finwise.finwise_api.exception;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String erro,
        String mensagem,
        OffsetDateTime timestamp,
        Map<String, String> campos // preenchido apenas quando houver erro de validação (@Valid)
) {
    public static ApiErrorResponse of(int status, String erro, String mensagem) {
        return new ApiErrorResponse(status, erro, mensagem, OffsetDateTime.now(), null);
    }

    public static ApiErrorResponse ofValidation(int status, String mensagem, Map<String, String> campos) {
        return new ApiErrorResponse(status, "Erro de validação", mensagem, OffsetDateTime.now(), campos);
    }
}