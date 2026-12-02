package com.finwise.finwise_api.dto;

import com.finwise.finwise_api.entity.Usuario;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String telefone,
        BigDecimal salario,
        OffsetDateTime criadoEm
) {
    public static UsuarioResponseDTO fromEntity(Usuario u) {
        return new UsuarioResponseDTO(
                u.getId(), u.getNome(), u.getEmail(),
                u.getTelefone(), u.getSalario(), u.getCriadoEm()
        );
    }
}