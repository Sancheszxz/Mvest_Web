package com.mvest.ui;

import com.mvest.model.Usuario;
import com.mvest.ui.diretoria.DashboardDiretoriaPanel;
import com.mvest.ui.diretoria.RelatoriosPanel;
import com.mvest.ui.gestao.FornecedoresPanel; // novo painel
import com.mvest.ui.gestao.GestaoMateriaisPanel;
import com.mvest.ui.operador.ControleEstoquePanel;
import com.mvest.ui.solicitacoes.SolicitacoesPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {

    private final Usuario usuarioLogado;
    private final JPanel contentPanel;
    private final JLabel titleLabel;

    public MainFrame(Usuario usuario) {
        this.usuarioLogado = usuario;

        if (usuarioLogado == null) {
            JOptionPane.showMessageDialog(null, "Erro crítico ao iniciar a sessão. O usuário é nulo.", "Erro", JOptionPane.ERROR_MESSAGE);
            System.exit(1); 
        }
        
        setTitle("MVEST - Sistema de Gestão");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        titleLabel = new JLabel("", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        JLabel userLabel = new JLabel("Usuário: " + usuarioLogado.getNome() + " (" + usuarioLogado.getTipoUsuario() + ")");
        headerPanel.add(userLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        menuPanel.setBackground(Color.LIGHT_GRAY);

        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        configurarMenu(menuPanel);
        add(menuPanel, BorderLayout.WEST);

        mostrarTelaInicial();
    }

    private void configurarMenu(JPanel menuPanel) {
        String tipoUsuario = usuarioLogado.getTipoUsuario();

        if ("Diretoria".equals(tipoUsuario)) {
            addMenuButton(menuPanel, "Dashboard");
            addMenuButton(menuPanel, "Materiais");
            addMenuButton(menuPanel, "Fornecedores");
            addMenuButton(menuPanel, "Solicitações");
            addMenuButton(menuPanel, "Relatórios");
        } else if ("Estagiario".equals(tipoUsuario)) {
            addMenuButton(menuPanel, "Gestão de Materiais");
        } else if ("Operador".equals(tipoUsuario)) {
            addMenuButton(menuPanel, "Controle de Estoque");
            addMenuButton(menuPanel, "Solicitações");
        }
    }

    private void addMenuButton(JPanel panel, String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getMinimumSize().height));
        button.addActionListener(e -> trocarPainel(text));
        panel.add(button);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }
    
    private void mostrarTelaInicial() {
        String tipoUsuario = usuarioLogado.getTipoUsuario();
        switch (tipoUsuario) {
            case "Diretoria":
                trocarPainel("Dashboard");
                break;
            case "Estagiario":
                trocarPainel("Gestão de Materiais");
                break;
            case "Operador":
                trocarPainel("Controle de Estoque");
                break;
            default:
                contentPanel.add(new JLabel("Bem-vindo!"));
                break;
        }
    }

    private void trocarPainel(String nomePainel) {
        contentPanel.removeAll();
        titleLabel.setText(nomePainel.toUpperCase());

        switch (nomePainel) {
            case "Dashboard":
                contentPanel.add(new DashboardDiretoriaPanel(), BorderLayout.CENTER);
                break;
            case "Gestão de Materiais":
            case "Materiais":
                contentPanel.add(new GestaoMateriaisPanel(), BorderLayout.CENTER);
                break;
            case "Fornecedores":
                contentPanel.add(new FornecedoresPanel(), BorderLayout.CENTER);
                break;
            case "Controle de Estoque":
                 contentPanel.add(new ControleEstoquePanel(), BorderLayout.CENTER);
                break;
            case "Solicitações":
                 contentPanel.add(new SolicitacoesPanel(), BorderLayout.CENTER);
                break;
            case "Relatórios":
                 contentPanel.add(new RelatoriosPanel(), BorderLayout.CENTER);
                break;
            default:
                contentPanel.add(new JLabel("Painel não implementado: " + nomePainel, SwingConstants.CENTER));
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
}