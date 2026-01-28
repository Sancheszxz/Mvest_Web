package com.mvest.ui.gestao;

import com.mvest.dao.FornecedorDAO;
import com.mvest.model.Fornecedor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;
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

public class FornecedoresPanel extends JPanel {

    private JTable fornecedoresTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;
    private final FornecedorDAO fornecedorDAO;

    public FornecedoresPanel() {
        this.fornecedorDAO = new FornecedorDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JButton newFornecedorButton = new JButton("Novo Fornecedor");
        topPanel.add(newFornecedorButton, BorderLayout.WEST);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Pesquisar:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Nome", "Contato"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        fornecedoresTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        fornecedoresTable.setRowSorter(sorter);
        add(new JScrollPane(fornecedoresTable), BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton editButton = new JButton("Editar");
        JButton deleteButton = new JButton("Excluir");
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        newFornecedorButton.addActionListener(e -> {
            NovoFornecedorDialog dialog = new NovoFornecedorDialog((Frame) SwingUtilities.getWindowAncestor(this), this, null);
            dialog.setVisible(true);
        });

        editButton.addActionListener(e -> editarFornecedorSelecionado());
        deleteButton.addActionListener(e -> excluirFornecedorSelecionado());
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        
        loadFornecedores();
    }

    public void loadFornecedores() {
        tableModel.setRowCount(0);
        try {
            List<Fornecedor> fornecedores = fornecedorDAO.listarTodos();
            for (Fornecedor f : fornecedores) {
                Vector<Object> row = new Vector<>();
                row.add(f.getId());
                row.add(f.getNome());
                row.add(f.getContato());
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar fornecedores: " + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void filterTable() {
        String text = searchField.getText();
        sorter.setRowFilter(text.trim().length() == 0 ? null : RowFilter.regexFilter("(?i)" + text));
    }

    private void editarFornecedorSelecionado() {
        int selectedRow = fornecedoresTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = fornecedoresTable.convertRowIndexToModel(selectedRow);
            int fornecedorId = (int) tableModel.getValueAt(modelRow, 0);
            try {
                Fornecedor fornecedor = fornecedorDAO.buscarPorId(fornecedorId);
                if (fornecedor != null) {
                    NovoFornecedorDialog dialog = new NovoFornecedorDialog((Frame) SwingUtilities.getWindowAncestor(this), this, fornecedor);
                    dialog.setVisible(true);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao buscar fornecedor: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um fornecedor para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void excluirFornecedorSelecionado() {
        int selectedRow = fornecedoresTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = fornecedoresTable.convertRowIndexToModel(selectedRow);
            int fornecedorId = (int) tableModel.getValueAt(modelRow, 0);
            String nome = (String) tableModel.getValueAt(modelRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this, "Deseja excluir o fornecedor '" + nome + "'?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    fornecedorDAO.excluir(fornecedorId);
                    loadFornecedores();
                    JOptionPane.showMessageDialog(this, "Fornecedor excluído com sucesso.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir fornecedor: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um fornecedor para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }
}