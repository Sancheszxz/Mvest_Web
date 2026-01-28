package com.mvest.ui.solicitacoes;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ButtonEditor extends DefaultCellEditor {

    protected JButton button;
    private JTable table;
    private int row;

    public ButtonEditor(JCheckBox checkBox) {
        super(checkBox);
        button = new JButton();
        button.setOpaque(true);

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fireEditingCanceled();
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                if (row >= 0 && row < model.getRowCount()) {
                    model.removeRow(row);
                }
            }
        });
    }
    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        this.table = table;
        this.row = row;

        button.setText((value == null) ? "" : value.toString());
        return button;
    }
}