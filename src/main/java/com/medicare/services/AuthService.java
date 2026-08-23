package com.medicare.services;

import com.medicare.entities.Usuario;
import com.medicare.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Autentica o usuário buscando por email e comparando a senha.
     * Retorna o Usuario se autenticado, ou null se credenciais inválidas.
     */
    public Usuario autenticar(String email, String senha) {
        Optional<Usuario> optUsuario = usuarioRepository.findByEmail(email);
        if (!optUsuario.isPresent()) {
            return null;
        }
        Usuario usuario = optUsuario.get();

        // Verifica se a conta está ativa
        if (!"ATIVO".equalsIgnoreCase(usuario.getStatus())) {
            return null;
        }

        // Comparação simples de senha (sem criptografia, adequado para protótipo)
        if (usuario.getSenha().equals(senha)) {
            return usuario;
        }
        return null;
    }
}
