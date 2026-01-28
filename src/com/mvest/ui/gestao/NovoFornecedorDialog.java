package com.mvest.ui.gestao;

import com.mvest.dao.FornecedorDAO;
import com.mvest.model.Fornecedor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class NovoFornecedorDialog extends JDialog {
    private JTextField nomeField;
    private JTextField contatoField;
    private FornecedorDAO fornecedorDAO;
    private Fornecedor fornecedorParaEditar;
    private FornecedoresPanel parentPanel;

    public NovoFornecedorDialog(Frame owner, FornecedoresPanel parentPanel, Fornecedor fornecedor) {
        super(owner, fornecedor == null ? "Novo Fornecedor" : "Editar Fornecedor", true);
        
        this.parentPanel = parentPanel;
        this.fornecedorDAO = new FornecedorDAO();
        this.fornecedorParaEditar = fornecedor;
        
        initUI();
        
        if (fornecedorParaEditar != null) {
            nomeField.setText(fornecedorParaEditar.getNome());
            contatoField.setText(fornecedorParaEditar.getContato());
        }
    }

    private void initUI() {
        setSize(400, 180);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1;
        nomeField = new JTextField(20);
        formPanel.add(nomeField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        formPanel.add(new JLabel("Contato:"), gbc);
        gbc.gridx = 1;
        contatoField = new JTextField();
        formPanel.add(contatoField, gbc);
        
        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton salvarButton = new JButton("Salvar");
        JButton cancelarButton = new JButton("Cancelar");
        buttonPanel.add(salvarButton);
        buttonPanel.add(cancelarButton);
        add(buttonPanel, BorderLayout.SOUTH);

        salvarButton.addActionListener(e -> salvarFornecedor());
        cancelarButton.addActionListener(e -> dispose());
    }

    private void salvarFornecedor() {
        if (nomeField.getText().trim().isEmpty() || contatoField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e contato são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (fornecedorParaEditar == null) { 
                Fornecedor novoFornecedor = new Fornecedor(0, nomeField.getText(), contatoField.getText());
                fornecedorDAO.inserir(novoFornecedor);
                JOptionPane.showMessageDialog(this, "Fornecedor cadastrado com sucesso!");
            } else { 
                fornecedorParaEditar.setNome(nomeField.getText());
                fornecedorParaEditar.setContato(contatoField.getText());
                fornecedorDAO.atualizar(fornecedorParaEditar);
                JOptionPane.showMessageDialog(this, "Fornecedor atualizado com sucesso!");
            }
            
            parentPanel.loadFornecedores(); 
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar fornecedor no banco de dados: " + ex.getMessage(), "Erro de Banco de Dados", JOptionPane.ERROR_MESSAGE);
        }
    }
}