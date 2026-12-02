package com.finwise.finwise_api.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "interacao_whatsapp")
public class InteracaoWhatsApp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario; // nulo = número ainda não identificado

    @Column(name = "numero_origem", nullable = false, length = 20)
    private String numeroOrigem;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "data_hora_recebimento", nullable = false)
    private OffsetDateTime dataHoraRecebimento = OffsetDateTime.now();

    @Column(nullable = false)
    private Boolean processada = false;

    public InteracaoWhatsApp() {
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getNumeroOrigem() { return numeroOrigem; }
    public void setNumeroOrigem(String numeroOrigem) { this.numeroOrigem = numeroOrigem; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public OffsetDateTime getDataHoraRecebimento() { return dataHoraRecebimento; }
    public void setDataHoraRecebimento(OffsetDateTime dataHoraRecebimento) { this.dataHoraRecebimento = dataHoraRecebimento; }

    public Boolean getProcessada() { return processada; }
    public void setProcessada(Boolean processada) { this.processada = processada; }
}