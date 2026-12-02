package com.finwise.finwise_api.controller;

import com.finwise.finwise_api.dto.SimulacaoRequestDTO;
import com.finwise.finwise_api.dto.SimulacaoResponseDTO;
import com.finwise.finwise_api.service.SimulacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulacoes")
public class SimulacaoController {

    private final SimulacaoService service;

    public SimulacaoController(SimulacaoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SimulacaoResponseDTO> simular(@RequestBody @Valid SimulacaoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.simular(dto));
    }

    @GetMapping
    public List<SimulacaoResponseDTO> listar(@RequestParam Long usuarioId) {
        return service.listarPorUsuario(usuarioId);
    }
}