package com.finwise.finwise_api.dto;

import com.finwise.finwise_api.entity.Transacao;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponseDTO(
        Long id,
        String tipo,
        Long categoriaId,
        String categoriaDescricao,
        BigDecimal valor,
        LocalDate data,
        String descricao,
        Boolean recebido,
        LocalDate dataVencimento,
        Boolean pago,
        boolean origemWhatsapp
) {
    public static TransacaoResponseDTO fromEntity(Transacao t) {
        return new TransacaoResponseDTO(
                t.getId(),
                t.getTipo(),
                t.getCategoria().getId(),
                t.getCategoria().getDescricao(),
                t.getValor(),
                t.getData(),
                t.getDescricao(),
                t.getRecebido(),
                t.getDataVencimento(),
                t.getPago(),
                t.getInteracaoWhatsappId() != null
        );
    }
}