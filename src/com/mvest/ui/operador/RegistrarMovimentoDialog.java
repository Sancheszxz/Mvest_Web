package com.mvest.ui.operador;

import javax.swing.*;
import java.awt.*;

public class RegistrarMovimentoDialog extends JDialog {

    private JButton registerButton;
    private JCheckBox validationCheckBox;

    public RegistrarMovimentoDialog(Frame owner, String title) {
        super(owner, title, true);
        setSize(400, 250);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Material:"), gbc);

        gbc.gridx = 1;
        formPanel.add(new JComboBox<>(new String[]{"Caneta Azul", "Pilha", "Caixa de Giz"}), gbc); 

        gbc.gridy++;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Quantidade:"), gbc);

        gbc.gridx = 1;
        formPanel.add(new JTextField(), gbc);

        if (title.contains("Saída")) {
            gbc.gridy++;
            gbc.gridx = 0;
            formPanel.add(new JLabel("Solicitação:"), gbc); 

            gbc.gridx = 1;
            formPanel.add(new JComboBox<>(new String[]{"Escola A", "Escola B", "Escola C"}), gbc);
        }

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        validationCheckBox = new JCheckBox("Enviar para validação da Diretoria"); 
        formPanel.add(validationCheckBox, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        registerButton = new JButton("Registrar"); 
        JButton cancelButton = new JButton("Cancelar"); 
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        registerButton.setEnabled(false); 
        validationCheckBox.addActionListener(e -> registerButton.setEnabled(validationCheckBox.isSelected())); 

        registerButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Movimento registrado e enviado para validação.");
            dispose();
        });
        
        cancelButton.addActionListener(e -> dispose());
        
    }
}