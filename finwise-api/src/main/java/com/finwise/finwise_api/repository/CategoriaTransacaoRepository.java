package com.finwise.finwise_api.repository;

import com.finwise.finwise_api.entity.CategoriaTransacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaTransacaoRepository extends JpaRepository<CategoriaTransacao, Long> {

    // Exemplo de query automática do Spring Data JPA pelo nome do método
    List<CategoriaTransacao> findByTipo(String tipo);
}