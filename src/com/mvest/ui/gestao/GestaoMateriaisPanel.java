package com.mvest.ui.gestao;

import com.mvest.dao.FornecedorDAO;
import com.mvest.dao.MaterialDAO;
import com.mvest.model.Fornecedor;
import com.mvest.model.Material;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class GestaoMateriaisPanel extends JPanel {

    private JTable materialsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;
    private MaterialDAO materialDAO;

    public GestaoMateriaisPanel() {
        this.materialDAO = new MaterialDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JButton newMaterialButton = new JButton("Novo Material");
        topPanel.add(newMaterialButton, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Pesquisar:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Nome", "Quantidade em Estoque", "Fornecedor"};
        tableModel = new DefaultTableModel(columnNames, 0) {
             @Override
             public boolean isCellEditable(int row, int column) {
                 return false; 
             }
        };
        materialsTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        materialsTable.setRowSorter(sorter);
        add(new JScrollPane(materialsTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton editButton = new JButton("Editar");
        JButton deleteButton = new JButton("Excluir");
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        newMaterialButton.addActionListener(e -> {
            NovoMaterialDialog dialog = new NovoMaterialDialog((Frame) SwingUtilities.getWindowAncestor(this), this);
            dialog.setVisible(true);
        });

        editButton.addActionListener(e -> editarMaterialSelecionado());
        deleteButton.addActionListener(e -> excluirMaterialSelecionado());
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        
        loadMaterials(); 
    }

    public void loadMaterials() {
        tableModel.setRowCount(0);
        try {
            FornecedorDAO fornecedorDAO = new FornecedorDAO();
            List<Fornecedor> fornecedores = fornecedorDAO.listarTodos();
            Map<Integer, String> fornecedorMap = fornecedores.stream()
                    .collect(Collectors.toMap(Fornecedor::getId, Fornecedor::getNome));

            List<Material> materiais = materialDAO.listarTodos();
            for (Material mat : materiais) {
                Vector<Object> row = new Vector<>();
                row.add(mat.getId());
                row.add(mat.getNome());
                row.add(mat.getQuantidadeEmEstoque());
                row.add(fornecedorMap.getOrDefault(mat.getFornecedorId(), "Não encontrado"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar materiais: " + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterTable() {
        String text = searchField.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1)); 
        }
    }

    private void editarMaterialSelecionado() {
        int selectedRow = materialsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = materialsTable.convertRowIndexToModel(selectedRow);
            int materialId = (int) tableModel.getValueAt(modelRow, 0);

            try {
                Material material = materialDAO.buscarPorId(materialId);
                if (material != null) {
                    NovoMaterialDialog dialog = new NovoMaterialDialog((Frame) SwingUtilities.getWindowAncestor(this), this, material);
                    dialog.setVisible(true);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao buscar material para edição: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um material na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void excluirMaterialSelecionado() {
        int selectedRow = materialsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = materialsTable.convertRowIndexToModel(selectedRow);
            int materialId = (int) tableModel.getValueAt(modelRow, 0);
            String materialNome = (String) tableModel.getValueAt(modelRow, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Tem certeza que deseja excluir o material '" + materialNome + "'?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    materialDAO.excluir(materialId);
                    loadMaterials(); 
                    JOptionPane.showMessageDialog(this, "Material excluído com sucesso.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir material: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um material na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }
}