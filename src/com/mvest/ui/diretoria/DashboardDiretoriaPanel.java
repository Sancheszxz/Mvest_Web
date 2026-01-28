package com.mvest.ui.diretoria;

import com.mvest.dao.MaterialDAO;
import com.mvest.dao.SolicitacaoDAO;
import com.mvest.model.Material;
import com.mvest.model.Solicitacao;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;

public class DashboardDiretoriaPanel extends JPanel {

    private JList<Solicitacao> pendingOperationsList;
    private DefaultListModel<Solicitacao> listModel;
    private JTextArea lowStockTextArea;

    public DashboardDiretoriaPanel() {
        setLayout(new GridLayout(2, 2, 15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel pendingOpsPanel = createCardPanel("Operações Pendentes de Validação");
        listModel = new DefaultListModel<>();
        pendingOperationsList = new JList<>(listModel);
        pendingOpsPanel.add(new JScrollPane(pendingOperationsList), BorderLayout.CENTER);
        JButton detailsButton = new JButton("Ver Detalhes");
        detailsButton.addActionListener(e -> verDetalhesSolicitacao());
        pendingOpsPanel.add(detailsButton, BorderLayout.SOUTH);
        add(pendingOpsPanel);

        JPanel lowStockPanel = createCardPanel("Materiais em Baixo Estoque");
        lowStockTextArea = new JTextArea();
        lowStockTextArea.setEditable(false);
        lowStockPanel.add(new JScrollPane(lowStockTextArea), BorderLayout.CENTER);
        add(lowStockPanel);
        
        add(new JPanel()); 

        loadAllData();
    }
    private void loadAllData() {
        loadPendingOperations();
        loadLowStockMaterials();
    }
    public void loadPendingOperations() {
        try {
            SolicitacaoDAO dao = new SolicitacaoDAO();
            List<Solicitacao> pendentes = dao.listarPendentes();
            listModel.clear();
            if (pendentes.isEmpty()) {
                listModel.addElement(new Solicitacao(0, null, "Nenhuma operação pendente.", ""));
            } else {
                pendentes.forEach(listModel::addElement);
            }
        } catch (SQLException e) {
            listModel.clear();
            listModel.addElement(new Solicitacao(0, null, "Erro ao carregar dados.", ""));
            JOptionPane.showMessageDialog(this, "Erro ao carregar operações pendentes: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void loadLowStockMaterials() {
        try {
            MaterialDAO dao = new MaterialDAO();
            List<Material> materiais = dao.listarBaixoEstoque(200);
            lowStockTextArea.setText("");
            if (materiais.isEmpty()) {
                lowStockTextArea.setText("Nenhum material com baixo estoque.");
            } else {
                for (Material m : materiais) {
                    lowStockTextArea.append(m.getNome() + ": " + m.getQuantidadeEmEstoque() + " unidades\n");
                }
            }
        } catch (SQLException e) {
            lowStockTextArea.setText("Erro ao carregar dados do estoque.");
            JOptionPane.showMessageDialog(this, "Erro ao carregar materiais com baixo estoque: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void verDetalhesSolicitacao() {
        Solicitacao selecionada = pendingOperationsList.getSelectedValue();
        if (selecionada != null && selecionada.getId() != 0) {
            JOptionPane.showMessageDialog(this, "Abrindo detalhes para a Solicitação ID: " + selecionada.getId() + "\nEscola: " + selecionada.getEscola());
        } else {
            JOptionPane.showMessageDialog(this, "Selecione uma operação válida para ver os detalhes.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }
    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), title, TitledBorder.LEFT, TitledBorder.TOP));
        return panel;
    }
}