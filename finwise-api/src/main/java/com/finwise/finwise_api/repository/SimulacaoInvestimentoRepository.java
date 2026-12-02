package com.finwise.finwise_api.repository;

import com.finwise.finwise_api.entity.SimulacaoInvestimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SimulacaoInvestimentoRepository extends JpaRepository<SimulacaoInvestimento, Long> {

    List<SimulacaoInvestimento> findByUsuarioIdOrderByCriadoEmDesc(Long usuarioId);
}