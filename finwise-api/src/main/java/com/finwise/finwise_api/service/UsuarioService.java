package com.finwise.finwise_api.service;

import com.finwise.finwise_api.dto.UsuarioRequestDTO;
import com.finwise.finwise_api.dto.UsuarioResponseDTO;
import com.finwise.finwise_api.entity.Usuario;
import com.finwise.finwise_api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenhaHash(dto.senha()); // Temporário: na aula de Segurança aplicaremos BCrypt
        usuario.setTelefone(dto.telefone());
        usuario.setSalario(dto.salario());

        Usuario salvo = repository.save(usuario);
        return UsuarioResponseDTO.fromEntity(salvo);
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return repository.findAll()
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }
}