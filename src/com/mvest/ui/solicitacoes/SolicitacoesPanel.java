package com.mvest.ui.solicitacoes;

import com.mvest.dao.SolicitacaoDAO;
import com.mvest.model.Solicitacao; 
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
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

public class SolicitacoesPanel extends JPanel {

    private JTable solicitacoesTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final SolicitacaoDAO solicitacaoDAO; 

    public SolicitacoesPanel() {
        this.solicitacaoDAO = new SolicitacaoDAO(); 
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(new JLabel("Pesquisar por Escola:"));
        searchField = new JTextField(25);
        topPanel.add(searchField);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Escola", "Data da Solicitação", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        solicitacoesTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        solicitacoesTable.setRowSorter(sorter);
        add(new JScrollPane(solicitacoesTable), BorderLayout.CENTER);
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton novaSolicitacaoButton = new JButton("Nova Solicitação");
        novaSolicitacaoButton.addActionListener(e -> {
            NovaSolicitacaoDialog dialog = new NovaSolicitacaoDialog((Frame) SwingUtilities.getWindowAncestor(this), this);
            dialog.setVisible(true);
        });
        bottomPanel.add(novaSolicitacaoButton);
        add(bottomPanel, BorderLayout.SOUTH);
        loadSolicitacoes();
    }
    
    private void filterTable() {
        String text = searchField.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1)); 
        }
    }

    public void loadSolicitacoes() {
        tableModel.setRowCount(0);
        try {
            List<Solicitacao> listaDeSolicitacoes = solicitacaoDAO.listarTodos();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            for (Solicitacao s : listaDeSolicitacoes) {
                Vector<Object> row = new Vector<>();
                row.add(s.getId());
                row.add(s.getEscola());
                row.add(sdf.format(s.getDataDaSolicitacao()));
                row.add(s.getStatus());
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar solicitações: " + ex.getMessage(), "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }
}