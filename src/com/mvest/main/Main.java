package com.mvest.main;

import com.mvest.model.Usuario;
import com.mvest.service.UsuarioService;
import com.mvest.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        
        // --- TESTE AUTOMATIZADO (SEM TELA) ---
        System.out.println(">>> Iniciando Testes de Lógica (Backend) <<<");
        UsuarioService testeService = new UsuarioService();
        
        // Teste 1: Tentar logar com senha vazia (Deve falhar)
        try {
            testeService.autenticar("admin", "");
            System.out.println("[FALHA] O sistema permitiu senha vazia.");
        } catch (Exception e) {
            System.out.println("[SUCESSO] Sistema bloqueou senha vazia: " + e.getMessage());
        }

        // Teste 2: Tentar logar com usuário errado (Deve falhar)
        try {
            testeService.autenticar("usuario_inexistente", "123");
            System.out.println("[FALHA] O sistema logou usuário inexistente.");
        } catch (Exception e) {
            System.out.println("[SUCESSO] Sistema bloqueou usuário errado: " + e.getMessage());
        }

        System.out.println(">>> Testes finalizados. Iniciando Interface Gráfica... <<<");
        // -------------------------------------

        // Inicia a Aplicação Real
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}