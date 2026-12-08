package org.example.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Общая основа для страниц-таблиц («Группы», «Занятия»):
 * заголовок, таблица, панель кнопок и полезные методы.
 * Конкретная страница наследует её и добавляет свои кнопки и формы.
 */
public abstract class TablePage extends JPanel {

    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JPanel buttons = AppStyle.card(new FlowLayout(FlowLayout.CENTER, 12, 0));
    protected final JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    protected TablePage(String title, String... columns) {
        super(new BorderLayout(0, 12));
        AppStyle.stylePage(this);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        headerRight.setOpaque(false);
        header.add(AppStyle.title(title), BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(AppStyle.scrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    // Загрузить данные страницы из базы
    public abstract void reload();

    // ID выбранной строки (первый столбец) или -1
    protected int selectedId(String what) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Сначала выберите " + what + " в таблице.");
            return -1;
        }
        return (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    protected Object valueAt(int id, int column) {
        for (int r = 0; r < model.getRowCount(); r++) {
            if ((int) model.getValueAt(r, 0) == id) return model.getValueAt(r, column);
        }
        return null;
    }

    // Диалог-форма: подписи слева, поля справа. true — нажали OK
    protected boolean showForm(String title, String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(AppStyle.label(labels[i]));
            form.add(fields[i]);
        }
        return JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Подтверждение",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
