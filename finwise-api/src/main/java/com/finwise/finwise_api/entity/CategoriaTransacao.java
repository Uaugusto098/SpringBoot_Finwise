package com.finwise.finwise_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria_transacao")
public class CategoriaTransacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId; // nulo = categoria padrão do sistema

    @Column(nullable = false, length = 80)
    private String descricao;

    @Column(nullable = false, length = 7)
    private String tipo; // 'ENTRADA' ou 'GASTO'

    // Construtor vazio obrigatório para o JPA
    public CategoriaTransacao() {
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}