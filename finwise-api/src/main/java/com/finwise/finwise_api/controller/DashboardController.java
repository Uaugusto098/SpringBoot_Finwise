package com.finwise.finwise_api.controller;

import com.finwise.finwise_api.dto.DashboardResponseDTO;
import com.finwise.finwise_api.service.ConsolidadoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ConsolidadoService consolidadoService;

    public DashboardController(ConsolidadoService consolidadoService) {
        this.consolidadoService = consolidadoService;
    }

    @GetMapping
    public DashboardResponseDTO consultar(
            @RequestParam Long usuarioId,
            @RequestParam int ano,
            @RequestParam int mes) {
        return consolidadoService.montarDashboard(usuarioId, ano, mes);
    }
}