package com.mvest.ui.gestao;

import com.mvest.dao.FornecedorDAO;
import com.mvest.dao.MaterialDAO;
import com.mvest.model.Fornecedor;
import com.mvest.model.Material;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class NovoMaterialDialog extends JDialog {

    private JTextField nomeField;
    private JTextField quantidadeField;
    private JComboBox<Fornecedor> fornecedorComboBox;
    private GestaoMateriaisPanel parentPanel;
    private MaterialDAO materialDAO;
    private Material materialParaEditar; 

    public NovoMaterialDialog(Frame owner, GestaoMateriaisPanel parentPanel) {
        super(owner, "Cadastrar Novo Material", true);
        this.parentPanel = parentPanel;
        this.materialDAO = new MaterialDAO();
        this.materialParaEditar = null; 
        initUI();
    }

    public NovoMaterialDialog(Frame owner, GestaoMateriaisPanel parentPanel, Material materialParaEditar) {
        super(owner, "Editar Material", true);
        this.parentPanel = parentPanel;
        this.materialDAO = new MaterialDAO();
        this.materialParaEditar = materialParaEditar; 
        initUI();
        preencherCampos();
    }

    private void initUI() {
        setSize(400, 200);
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
        formPanel.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 1;
        quantidadeField = new JTextField();
        formPanel.add(quantidadeField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        formPanel.add(new JLabel("Fornecedor:"), gbc);
        gbc.gridx = 1;
        fornecedorComboBox = new JComboBox<>();
        carregarFornecedores();
        formPanel.add(fornecedorComboBox, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton salvarButton = new JButton("Salvar");
        JButton cancelarButton = new JButton("Cancelar");
        buttonPanel.add(salvarButton);
        buttonPanel.add(cancelarButton);
        add(buttonPanel, BorderLayout.SOUTH);

        salvarButton.addActionListener(e -> salvarMaterial());
        cancelarButton.addActionListener(e -> dispose());
    }

    private void carregarFornecedores() {
        try {
            FornecedorDAO fornecedorDAO = new FornecedorDAO();
            List<Fornecedor> fornecedores = fornecedorDAO.listarTodos();
            fornecedores.forEach(fornecedorComboBox::addItem);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar fornecedores: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void preencherCampos() {
        if (materialParaEditar != null) {
            nomeField.setText(materialParaEditar.getNome());
            quantidadeField.setText(String.valueOf(materialParaEditar.getQuantidadeEmEstoque()));
            for (int i = 0; i < fornecedorComboBox.getItemCount(); i++) {
                if (fornecedorComboBox.getItemAt(i).getId() == materialParaEditar.getFornecedorId()) {
                    fornecedorComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void salvarMaterial() {
        if (nomeField.getText().isEmpty() || quantidadeField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e quantidade são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String nome = nomeField.getText();
            int quantidade = Integer.parseInt(quantidadeField.getText());
            Fornecedor fornecedorSelecionado = (Fornecedor) fornecedorComboBox.getSelectedItem();

            if (fornecedorSelecionado == null) {
                JOptionPane.showMessageDialog(this, "Selecione um fornecedor.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (materialParaEditar == null) { 
                Material novoMaterial = new Material(0, nome, quantidade, fornecedorSelecionado.getId());
                materialDAO.inserir(novoMaterial);
                JOptionPane.showMessageDialog(this, "Material salvo com sucesso!");
            } else { 
                materialParaEditar.setNome(nome);
                materialParaEditar.setQuantidadeEmEstoque(quantidade);
                materialParaEditar.setFornecedorId(fornecedorSelecionado.getId());
                materialDAO.atualizar(materialParaEditar);
                JOptionPane.showMessageDialog(this, "Material atualizado com sucesso!");
            }

            parentPanel.loadMaterials();
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "A quantidade deve ser um número.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar no banco de dados: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}