package com.finwise.finwise_api.service;

import com.finwise.finwise_api.dto.WhatsAppMensagemRequestDTO;
import com.finwise.finwise_api.dto.WhatsAppWebhookResponseDTO;
import com.finwise.finwise_api.entity.*;
import com.finwise.finwise_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WhatsAppService {

    // Captura valor numérico (ex: 59,00 ou 2500 ou 120.50) seguido de texto opcional
    private static final Pattern PADRAO_MENSAGEM = Pattern.compile("^\\s*(\\d+(?:[.,]\\d{1,2})?)\\s*(.*)$");

    private final InteracaoWhatsAppRepository interacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaTransacaoRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ConsolidadoService consolidadoService;

    public WhatsAppService(InteracaoWhatsAppRepository interacaoRepository,
                           UsuarioRepository usuarioRepository,
                           CategoriaTransacaoRepository categoriaRepository,
                           TransacaoRepository transacaoRepository,
                           ConsolidadoService consolidadoService) {
        this.interacaoRepository = interacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
        this.consolidadoService = consolidadoService;
    }

    @Transactional
    public WhatsAppWebhookResponseDTO processarMensagem(WhatsAppMensagemRequestDTO dto) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByTelefone(dto.numeroOrigem());

        // 1. Sempre grava a mensagem bruta para rastreabilidade
        InteracaoWhatsApp interacao = new InteracaoWhatsApp();
        interacao.setUsuario(usuarioOpt.orElse(null));
        interacao.setNumeroOrigem(dto.numeroOrigem());
        interacao.setMensagem(dto.mensagem());
        interacao.setProcessada(false);
        interacao = interacaoRepository.save(interacao);

        // 2. RN006 / RI007: bloqueia se o telefone não pertence a nenhum usuário
        if (usuarioOpt.isEmpty()) {
            return new WhatsAppWebhookResponseDTO(
                    interacao.getId(),
                    false,
                    "Número não identificado. Cadastre este WhatsApp no seu perfil do FinWise para registrar lançamentos."
            );
        }

        // 3. RN007: extrai valor e descrição; se não entender, pede complemento
        Matcher matcher = PADRAO_MENSAGEM.matcher(dto.mensagem());
        if (!matcher.matches()) {
            return new WhatsAppWebhookResponseDTO(
                    interacao.getId(),
                    false,
                    "Não consegui identificar o valor. Envie no formato: valor + descrição (ex: 59,00 comida ou 2500 salário)."
            );
        }

        BigDecimal valor = new BigDecimal(matcher.group(1).replace(",", "."));
        String textoRestante = matcher.group(2).trim();

        if (valor.compareTo(BigDecimal.ZERO) <= 0 || textoRestante.isEmpty()) {
            return new WhatsAppWebhookResponseDTO(
                    interacao.getId(),
                    false,
                    "Informe um valor maior que zero e uma descrição (ex: 59,00 comida)."
            );
        }

        // 4. Define se é ENTRADA ou GASTO e escolhe a categoria compatível
        String textoLower = textoRestante.toLowerCase();
        boolean isEntrada = textoLower.contains("salário")
                || textoLower.contains("salario")
                || textoLower.contains("rendimento")
                || textoLower.contains("recebi");

        String tipo = isEntrada ? "ENTRADA" : "GASTO";
        CategoriaTransacao categoria = selecionarCategoria(tipo, textoLower);

        // 5. Cria a transação vinculada à interação do WhatsApp
        Usuario usuario = usuarioOpt.get();
        LocalDate hoje = LocalDate.now();

        Transacao transacao = new Transacao();
        transacao.setUsuario(usuario);
        transacao.setCategoria(categoria);
        transacao.setTipo(tipo);
        transacao.setValor(valor);
        transacao.setData(hoje);
        transacao.setDescricao(dto.mensagem());
        transacao.setInteracaoWhatsappId(interacao.getId());

        if (isEntrada) {
            transacao.setRecebido(true);
            transacao.setDataVencimento(null);
            transacao.setPago(null);
        } else {
            transacao.setDataVencimento(hoje);
            transacao.setPago(true);
            transacao.setRecebido(null);
        }

        transacaoRepository.save(transacao);
        consolidadoService.recalcularMes(usuario, hoje);

        // 6. Marca a interação como processada
        interacao.setProcessada(true);
        interacaoRepository.save(interacao);

        String resumo = String.format(
                "%s de R$ %.2f registrado em %s!",
                isEntrada ? "Receita" : "Gasto", valor, categoria.getDescricao()
        );
        return new WhatsAppWebhookResponseDTO(interacao.getId(), true, resumo);
    }

    private CategoriaTransacao selecionarCategoria(String tipo, String textoLower) {
        List<CategoriaTransacao> categorias = categoriaRepository.findByTipo(tipo);
        if (categorias.isEmpty()) {
            throw new IllegalStateException("Nenhuma categoria cadastrada para o tipo " + tipo);
        }

        // Tenta casar palavras-chave simples com as categorias padrão
        for (CategoriaTransacao cat : categorias) {
            String desc = cat.getDescricao().toLowerCase();
            if (textoLower.contains(desc)
                    || (desc.equals("alimentação") && (textoLower.contains("comida") || textoLower.contains("almoço") || textoLower.contains("lanche")))
                    || (desc.equals("transporte") && (textoLower.contains("uber") || textoLower.contains("ônibus") || textoLower.contains("gasolina")))) {
                return cat;
            }
        }
        return categorias.get(0); // fallback para a primeira categoria do tipo
    }
}