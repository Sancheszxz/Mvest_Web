package com.mvest.service;

import com.mvest.dao.UsuarioDAO;
import com.mvest.model.Usuario;

public class UsuarioService {
    
    private UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public Usuario autenticar(String username, String senha) throws Exception {
        
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("O usuário deve ser informado.");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new Exception("A senha deve ser informada.");
        }

        Usuario usuario = usuarioDAO.autenticar(username, senha);
        
        if (usuario == null) {
            throw new Exception("Credenciais inválidas.");
        }
        
        return usuario;
    }
}