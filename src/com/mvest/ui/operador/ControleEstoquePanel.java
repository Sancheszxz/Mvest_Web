package com.mvest.ui.operador;

import com.mvest.dao.MaterialDAO;
import com.mvest.model.Material;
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

public class ControleEstoquePanel extends JPanel {
    private JTable materialsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final MaterialDAO materialDAO;

    public ControleEstoquePanel() {
        this.materialDAO = new MaterialDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(new JLabel("Pesquisar Material:"));
        searchField = new JTextField(25);
        topPanel.add(searchField);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Nome", "Quantidade em Estoque"};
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
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton entradaButton = new JButton("Entrada");
        JButton saidaButton = new JButton("Saída");

        entradaButton.addActionListener(e -> {
            RegistrarMovimentoDialog dialog = new RegistrarMovimentoDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), "Registrar Entrada de Material");
            dialog.setVisible(true);
            loadMaterials();
        });

        saidaButton.addActionListener(e -> {
            RegistrarMovimentoDialog dialog = new RegistrarMovimentoDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), "Registrar Saída de Material");
            dialog.setVisible(true);
            loadMaterials();
        });

        actionPanel.add(entradaButton);
        actionPanel.add(saidaButton);
        add(actionPanel, BorderLayout.SOUTH);

        loadMaterials();
    }

    private void filterTable() {
        String text = searchField.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1));
        }
    }

    private void loadMaterials() {
        tableModel.setRowCount(0);
        try {
            List<Material> materiais = materialDAO.listarTodos();
            for (Material mat : materiais) {
                Vector<Object> row = new Vector<>();
                row.add(mat.getId());
                row.add(mat.getNome());
                row.add(mat.getQuantidadeEmEstoque());
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar materiais do estoque: " + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
}