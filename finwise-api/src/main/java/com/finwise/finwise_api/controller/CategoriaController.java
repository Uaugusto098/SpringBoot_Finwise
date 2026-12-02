package com.finwise.finwise_api.controller;

import com.finwise.finwise_api.entity.CategoriaTransacao;
import com.finwise.finwise_api.repository.CategoriaTransacaoRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaTransacaoRepository repository;

    // Injeção de dependência via construtor (o Spring entrega o repository pronto)
    public CategoriaController(CategoriaTransacaoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CategoriaTransacao> listarTodas() {
        return repository.findAll();
    }
}