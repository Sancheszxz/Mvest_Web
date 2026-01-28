package com.mvest.ui.diretoria;

import javax.swing.*;
import java.awt.*;

public class DetalhesOperacaoDialog extends JDialog {

    public DetalhesOperacaoDialog(Frame owner) {
        super(owner, "Detalhes da Operação", true); 
        setSize(450, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JTextArea detailsArea = new JTextArea();
        detailsArea.setText("Usuário: Operador de Estoque\n" +
                            "Data: 2025-07-10\n" +
                            "Material: Caneta Azul\n" +
                            "Quantidade: 50\n" +
                            "Tipo: Saída\n" +
                            "Solicitação: Escola D");
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton approveButton = new JButton("Aprovar"); 
        JButton rejectButton = new JButton("Rejeitar"); 

        approveButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Operação APROVADA com sucesso!");
            dispose();
        });

        rejectButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Operação REJEITADA.");
            dispose();
        });

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}