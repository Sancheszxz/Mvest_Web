package com.mvest.ui;

import com.mvest.service.UsuarioService; // MUDOU: Importa o Service, não o DAO
import com.mvest.model.Usuario;

import javax.swing.*;
import java.awt.*;
// Não precisamos mais importar java.sql.SQLException, pois a UI não deve saber de SQL

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private UsuarioService usuarioService; // MUDOU: Variável agora é do Service

    public LoginFrame() {
        setTitle("MVEST - Acesso ao Sistema");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Acesso ao sistema MVEST", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        // MUDOU: Instanciamos a camada de Serviço
        this.usuarioService = new UsuarioService();
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Usuário:"), gbc);

        gbc.gridx = 1;
        userField = new JTextField(15);
        formPanel.add(userField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Senha:"), gbc);

        gbc.gridx = 1;
        passField = new JPasswordField(15);
        formPanel.add(passField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton loginButton = new JButton("Entrar");
        buttonPanel.add(loginButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = userField.getText();
        String password = new String(passField.getPassword());

        try {
            // MUDOU: Chamamos o Service. Ele valida campos vazios e checa senha.
            // Se algo der errado, ele lança uma Exception que cai no catch abaixo.
            Usuario usuarioAutenticado = usuarioService.autenticar(username, password);

            // Se chegou aqui, o login foi sucesso
            dispose();
            MainFrame mainFrame = new MainFrame(usuarioAutenticado);
            mainFrame.setVisible(true);

        } catch (Exception ex) {
            // MUDOU: Capturamos 'Exception' genérica que vem do Service.
            // A mensagem (ex.getMessage()) virá personalizada: "Senha vazia", "Usuário inválido", etc.
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Atenção",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}