package com.finwise.finwise_api.repository;

import com.finwise.finwise_api.entity.InteracaoWhatsApp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InteracaoWhatsAppRepository extends JpaRepository<InteracaoWhatsApp, Long> {

    List<InteracaoWhatsApp> findByProcessadaFalseOrderByDataHoraRecebimentoAsc();
}