package com.mvest.ui.diretoria;

import com.mvest.dao.MovimentacaoEstoqueDAO;
import com.mvest.dao.SolicitacaoDAO;
import com.mvest.model.Solicitacao;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

public class RelatoriosPanel extends JPanel {
    
    public RelatoriosPanel() {
        setLayout(new GridLayout(0, 1, 15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createReportCard("Relatório de Estoque – Últimas 5 Movimentações", getUltimasMovimentacoes()));
        add(createReportCard("Relatório de Fornecedores – Últimos Materiais Fornecidos", getUltimosFornecimentos()));
        add(createReportCard("Relatório de Solicitações Atendidas – Últimas 5 Aprovações", getUltimasAprovacoes()));
    }

    private String getUltimasMovimentacoes() {
        try {
            MovimentacaoEstoqueDAO dao = new MovimentacaoEstoqueDAO();
            List<String> movimentacoes = dao.listarRecentesFormatado(5);
            if (movimentacoes.isEmpty()) {
                return "Nenhuma movimentação registrada.";
            }
            return String.join("\n", movimentacoes);
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erro ao carregar o relatório de movimentações.";
        }
    }

    private String getUltimosFornecimentos() {
        try {
            MovimentacaoEstoqueDAO dao = new MovimentacaoEstoqueDAO();
            List<String> fornecimentos = dao.listarUltimosFornecimentos();
            if (fornecimentos.isEmpty()) {
                return "Nenhum fornecimento recente registrado.";
            }
            return String.join("\n", fornecimentos);
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erro ao carregar o relatório de fornecedores.";
        }
    }

    private String getUltimasAprovacoes() {
        try {
            SolicitacaoDAO dao = new SolicitacaoDAO();
            List<Solicitacao> aprovadas = dao.listarRecentesPorStatus("Aprovada", 5);
            
            if (aprovadas.isEmpty()) {
                return "Nenhuma solicitação aprovada recentemente.";
            }
            
            StringBuilder sb = new StringBuilder();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            
            for (Solicitacao s : aprovadas) {
                sb.append("- Escola ").append(s.getEscola())
                  .append(" (em ").append(sdf.format(s.getDataDaSolicitacao())).append(")\n");
            }
            return sb.toString();
        } catch (SQLException e) {
            e.printStackTrace();
            return "Erro ao carregar o relatório de aprovações.";
        }
    }
    
    private JPanel createReportCard(String title, String content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), title, TitledBorder.LEFT, TitledBorder.TOP));
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        contentArea.setEditable(false);
        contentArea.setOpaque(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(new JScrollPane(contentArea), BorderLayout.CENTER);
        return panel;
    }
}