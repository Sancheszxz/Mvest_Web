package com.mvest.ui.solicitacoes;

import com.mvest.model.Material;
import com.mvest.model.Solicitacao;
import com.mvest.service.MaterialService; 
import com.mvest.service.SolicitacaoService; 

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class NovaSolicitacaoDialog extends JDialog {

    private JTextField escolaField;
    private JTextField dataField;
    private SolicitacoesPanel parentPanel;

    private JComboBox<Material> materialComboBox;
    private JSpinner quantidadeSpinner;
    private JTable materiaisSolicitadosTable;
    private DefaultTableModel tableModel;
    
    
    private SolicitacaoService solicitacaoService;
    private MaterialService materialService;

    public NovaSolicitacaoDialog(Frame owner, SolicitacoesPanel parentPanel) {
        super(owner, "Registrar Nova Solicitação", true);
        this.parentPanel = parentPanel;
        
        
        this.solicitacaoService = new SolicitacaoService();
        this.materialService = new MaterialService();
        
        setSize(550, 450);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Escola:"));
        escolaField = new JTextField(15);
        infoPanel.add(escolaField);
        infoPanel.add(new JLabel("Data:"));
        dataField = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(new Date()), 10);
        infoPanel.add(dataField);
        
        JPanel addMaterialPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addMaterialPanel.setBorder(BorderFactory.createTitledBorder("Adicionar Material"));
        
        materialComboBox = new JComboBox<>();
        addMaterialPanel.add(new JLabel("Material:"));
        addMaterialPanel.add(materialComboBox);

        quantidadeSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        addMaterialPanel.add(new JLabel("Qtd:"));
        addMaterialPanel.add(quantidadeSpinner);
        
        JButton adicionarButton = new JButton("Adicionar");
        addMaterialPanel.add(adicionarButton);

        topPanel.add(infoPanel);
        topPanel.add(addMaterialPanel);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"Material", "Quantidade", "Ação"};
        tableModel = new DefaultTableModel(columnNames, 0);
        materiaisSolicitadosTable = new JTable(tableModel);
        
        materiaisSolicitadosTable.getColumn("Ação").setCellRenderer(new ButtonRenderer());
        materiaisSolicitadosTable.getColumn("Ação").setCellEditor(new ButtonEditor(new JCheckBox()));

        add(new JScrollPane(materiaisSolicitadosTable), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton salvarButton = new JButton("Salvar Solicitação");
        JButton cancelarButton = new JButton("Cancelar");
        buttonPanel.add(salvarButton);
        buttonPanel.add(cancelarButton);
        add(buttonPanel, BorderLayout.SOUTH);

        carregarMateriaisDisponiveis();
        adicionarButton.addActionListener(e -> adicionarMaterialNaTabela());
        salvarButton.addActionListener(e -> salvarSolicitacao());
        cancelarButton.addActionListener(e -> dispose());
    }
    
    private void carregarMateriaisDisponiveis() {
        try {
            
            materialService.listarTodos().forEach(materialComboBox::addItem);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar materiais: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarMaterialNaTabela() {
        Material materialSelecionado = (Material) materialComboBox.getSelectedItem();
        int quantidade = (int) quantidadeSpinner.getValue();

        if (materialSelecionado != null) {
            
            for(int i=0; i<tableModel.getRowCount(); i++) {
                Material m = (Material) tableModel.getValueAt(i, 0);
                if(m.getId() == materialSelecionado.getId()) {
                    JOptionPane.showMessageDialog(this, "Este material já foi adicionado.");
                    return;
                }
            }

            Vector<Object> row = new Vector<>();
            row.add(materialSelecionado);
            row.add(quantidade);
            row.add("Remover");
            tableModel.addRow(row);
        }
    }
    
    private void salvarSolicitacao() {
        
        if (escolaField.getText().trim().isEmpty() || tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "O nome da escola e ao menos um material são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            
            Date data = new SimpleDateFormat("dd/MM/yyyy").parse(dataField.getText());
            Solicitacao novaSolicitacao = new Solicitacao(0, data, escolaField.getText(), "Pendente");

            
            Map<Material, Integer> itensParaSalvar = new HashMap<>();
            
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Material material = (Material) tableModel.getValueAt(i, 0);
                int quantidade = (int) tableModel.getValueAt(i, 1);
                itensParaSalvar.put(material, quantidade);
            }

            
            solicitacaoService.registrarSolicitacao(novaSolicitacao, itensParaSalvar);
            
            
            JOptionPane.showMessageDialog(this, "Solicitação registrada com sucesso!");
            parentPanel.loadSolicitacoes();
            dispose();

        } catch (Exception ex) {
            
            JOptionPane.showMessageDialog(this, "Erro ao registrar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace(); 
        }
    }
}