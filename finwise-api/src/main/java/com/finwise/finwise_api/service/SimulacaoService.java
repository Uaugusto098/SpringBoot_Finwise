package com.finwise.finwise_api.service;

import com.finwise.finwise_api.dto.SimulacaoRequestDTO;
import com.finwise.finwise_api.dto.SimulacaoResponseDTO;
import com.finwise.finwise_api.entity.SimulacaoInvestimento;
import com.finwise.finwise_api.entity.Usuario;
import com.finwise.finwise_api.repository.SimulacaoInvestimentoRepository;
import com.finwise.finwise_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SimulacaoService {

    private final SimulacaoInvestimentoRepository simulacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public SimulacaoService(SimulacaoInvestimentoRepository simulacaoRepository,
                            UsuarioRepository usuarioRepository) {
        this.simulacaoRepository = simulacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public SimulacaoResponseDTO simular(SimulacaoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        BigDecimal montante = calcularMontante(
                dto.aporteInicial(),
                dto.aporteMensal(),
                dto.taxaDeJurosMensal(),
                dto.prazoMeses()
        );

        SimulacaoInvestimento sim = new SimulacaoInvestimento();
        sim.setUsuario(usuario);
        sim.setAporteInicial(dto.aporteInicial());
        sim.setAporteMensal(dto.aporteMensal());
        sim.setTaxaDeJurosMensal(dto.taxaDeJurosMensal());
        sim.setPrazoMeses(dto.prazoMeses());
        sim.setMontanteProjetado(montante);

        return SimulacaoResponseDTO.fromEntity(simulacaoRepository.save(sim));
    }

    public List<SimulacaoResponseDTO> listarPorUsuario(Long usuarioId) {
        return simulacaoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuarioId)
                .stream()
                .map(SimulacaoResponseDTO::fromEntity)
                .toList();
    }

    private BigDecimal calcularMontante(BigDecimal aporteInicial, BigDecimal aporteMensal,
                                        BigDecimal taxaPercentual, int prazoMeses) {
        double p = aporteInicial.doubleValue();
        double pmt = aporteMensal.doubleValue();
        double i = taxaPercentual.doubleValue() / 100.0;

        double resultado;
        if (i == 0.0) {
            resultado = p + (pmt * prazoMeses);
        } else {
            double fator = Math.pow(1.0 + i, prazoMeses);
            resultado = (p * fator) + (pmt * ((fator - 1.0) / i));
        }

        return BigDecimal.valueOf(resultado).setScale(2, RoundingMode.HALF_UP);
    }
}