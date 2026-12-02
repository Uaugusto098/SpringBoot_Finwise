package com.finwise.finwise_api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "simulacao_investimento")
public class SimulacaoInvestimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "aporte_inicial", nullable = false, precision = 14, scale = 2)
    private BigDecimal aporteInicial = BigDecimal.ZERO;

    @Column(name = "aporte_mensal", nullable = false, precision = 14, scale = 2)
    private BigDecimal aporteMensal = BigDecimal.ZERO;

    @Column(name = "taxa_de_juros_mensal", nullable = false, precision = 7, scale = 4)
    private BigDecimal taxaDeJurosMensal;

    @Column(name = "prazo_meses", nullable = false)
    private Integer prazoMeses;

    @Column(name = "montante_projetado", nullable = false, precision = 16, scale = 2)
    private BigDecimal montanteProjetado;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm = OffsetDateTime.now();

    public SimulacaoInvestimento() {
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public BigDecimal getAporteInicial() { return aporteInicial; }
    public void setAporteInicial(BigDecimal aporteInicial) { this.aporteInicial = aporteInicial; }

    public BigDecimal getAporteMensal() { return aporteMensal; }
    public void setAporteMensal(BigDecimal aporteMensal) { this.aporteMensal = aporteMensal; }

    public BigDecimal getTaxaDeJurosMensal() { return taxaDeJurosMensal; }
    public void setTaxaDeJurosMensal(BigDecimal taxaDeJurosMensal) { this.taxaDeJurosMensal = taxaDeJurosMensal; }

    public Integer getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(Integer prazoMeses) { this.prazoMeses = prazoMeses; }

    public BigDecimal getMontanteProjetado() { return montanteProjetado; }
    public void setMontanteProjetado(BigDecimal montanteProjetado) { this.montanteProjetado = montanteProjetado; }

    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
}