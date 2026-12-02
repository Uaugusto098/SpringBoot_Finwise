package com.finwise.finwise_api.controller;

import com.finwise.finwise_api.dto.*;
import com.finwise.finwise_api.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransacaoController {

    private final TransacaoService service;

    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    @PostMapping("/gastos")
    public ResponseEntity<TransacaoResponseDTO> criarGasto(@RequestBody @Valid GastoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarGasto(dto));
    }

    @GetMapping("/gastos")
    public List<TransacaoResponseDTO> listarGastos(@RequestParam Long usuarioId) {
        return service.listar(usuarioId, "GASTO");
    }

    @DeleteMapping("/gastos/{id}")
    public ResponseEntity<Void> deletarGasto(@PathVariable Long id, @RequestParam Long usuarioId) {
        service.deletar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/receitas")
    public ResponseEntity<TransacaoResponseDTO> criarReceita(@RequestBody @Valid ReceitaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarReceita(dto));
    }

    @GetMapping("/receitas")
    public List<TransacaoResponseDTO> listarReceitas(@RequestParam Long usuarioId) {
        return service.listar(usuarioId, "ENTRADA");
    }

    @DeleteMapping("/receitas/{id}")
    public ResponseEntity<Void> deletarReceita(@PathVariable Long id, @RequestParam Long usuarioId) {
        service.deletar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}