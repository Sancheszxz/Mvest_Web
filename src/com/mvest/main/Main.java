package com.mvest.main;

import com.mvest.model.Usuario;
import com.mvest.service.UsuarioService;
import com.mvest.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        
        
        System.out.println(">>> Iniciando Testes de Lógica (Backend) <<<");
        UsuarioService testeService = new UsuarioService();
        
        
        try {
            testeService.autenticar("admin", "");
            System.out.println("[FALHA] O sistema permitiu senha vazia.");
        } catch (Exception e) {
            System.out.println("[SUCESSO] Sistema bloqueou senha vazia: " + e.getMessage());
        }

        
        try {
            testeService.autenticar("usuario_inexistente", "123");
            System.out.println("[FALHA] O sistema logou usuário inexistente.");
        } catch (Exception e) {
            System.out.println("[SUCESSO] Sistema bloqueou usuário errado: " + e.getMessage());
        }

        System.out.println(">>> Testes finalizados. Iniciando Interface Gráfica... <<<");
        

        
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}