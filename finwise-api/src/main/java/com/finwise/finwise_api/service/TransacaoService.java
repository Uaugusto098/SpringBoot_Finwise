package com.finwise.finwise_api.service;

import com.finwise.finwise_api.dto.*;
import com.finwise.finwise_api.entity.*;
import com.finwise.finwise_api.repository.*;
import org.hibernate.service.spi.InjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;



@Service

public class TransacaoService   {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaTransacaoRepository categoriaRepository;
    private final ConsolidadoService consolidadoService;





    public TransacaoService(TransacaoRepository transacaoRepository,
                            UsuarioRepository usuarioRepository,
                            CategoriaTransacaoRepository categoriaRepository, ConsolidadoService consolidadoService) {

        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.consolidadoService=consolidadoService;

    }



    @Transactional
    public TransacaoResponseDTO registrarGasto(GastoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        CategoriaTransacao categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (!"GASTO".equals(categoria.getTipo())) {
            throw new IllegalArgumentException("A categoria informada não é do tipo GASTO.");
        }

        Transacao t = new Transacao();
        t.setUsuario(usuario);
        t.setCategoria(categoria);
        t.setTipo("GASTO");
        t.setValor(dto.valor());
        t.setData(dto.data());
        t.setDescricao(dto.descricao());
        t.setDataVencimento(dto.dataVencimento());
        t.setPago(dto.pago());
        t.setRecebido(null); // Obrigatório ser null para GASTO

        Transacao salva = transacaoRepository.save(t);
        consolidadoService.recalcularMes(usuario, salva.getData());
        return TransacaoResponseDTO.fromEntity(salva);


    }

    @Transactional
    public TransacaoResponseDTO registrarReceita(ReceitaRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        CategoriaTransacao categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (!"ENTRADA".equals(categoria.getTipo())) {
            throw new IllegalArgumentException("A categoria informada não é do tipo ENTRADA.");
        }

        Transacao t = new Transacao();
        t.setUsuario(usuario);
        t.setCategoria(categoria);
        t.setTipo("ENTRADA");
        t.setValor(dto.valor());
        t.setData(dto.data());
        t.setDescricao(dto.descricao());
        t.setRecebido(dto.recebido());
        t.setDataVencimento(null); // Obrigatório ser null para ENTRADA
        t.setPago(null);

        Transacao salva = transacaoRepository.save(t);
        consolidadoService.recalcularMes(usuario, salva.getData());
        return TransacaoResponseDTO.fromEntity(salva);


    }

    public List<TransacaoResponseDTO> listar(Long usuarioId, String tipo) {
        return transacaoRepository.findByUsuarioIdAndTipoOrderByDataDesc(usuarioId, tipo)
                .stream()
                .map(TransacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        Transacao t = transacaoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada para este usuário."));
        transacaoRepository.delete(t);
        transacaoRepository.delete(t);
        consolidadoService.recalcularMes(t.getUsuario(), t.getData());
    }
}