package com.finwise.finwise_api.controller;

import com.finwise.finwise_api.dto.WhatsAppMensagemRequestDTO;
import com.finwise.finwise_api.dto.WhatsAppWebhookResponseDTO;
import com.finwise.finwise_api.service.WhatsAppService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook/whatsapp")
public class WhatsAppWebhookController {

    private static final String VERIFY_TOKEN = "finwise-token-verificacao";

    private final WhatsAppService whatsAppService;

    public WhatsAppWebhookController(WhatsAppService whatsAppService) {
        this.whatsAppService = whatsAppService;
    }

    // Validação inicial exigida pela API oficial do WhatsApp (Meta)
    @GetMapping
    public ResponseEntity<String> verificarWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        if ("subscribe".equals(mode) && VERIFY_TOKEN.equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(403).body("Token inválido");
    }

    // Recebe mensagens e processa o lançamento financeiro
    @PostMapping
    public ResponseEntity<WhatsAppWebhookResponseDTO> receberMensagem(
            @RequestBody @Valid WhatsAppMensagemRequestDTO dto) {
        return ResponseEntity.ok(whatsAppService.processarMensagem(dto));
    }
}