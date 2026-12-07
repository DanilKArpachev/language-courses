package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Controller — логика CRUD: связывает интерфейс (таблицу Dashboard) с базой данных через DAO
public class Controller {

    private final DAO dao = new DAO();

    private final Component parent;          // окно, над которым показываются диалоги
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel countLabel;

    private List<Student> students = new ArrayList<>(); // последние загруженные данные

    public Controller(Component parent, JTable table, DefaultTableModel tableModel, JLabel countLabel) {
        this.parent = parent;
        this.table = table;
        this.tableModel = tableModel;
        this.countLabel = countLabel;
    }

    // ===== load: загрузить список из БД и обновить таблицу =====
    public void load() {
        try {
            students = dao.getAll();
            tableModel.setRowCount(0);
            for (Student s : students) {
                tableModel.addRow(new Object[]{
                        s.getId(), s.getName(), s.getAge(), s.getPhone(), s.getGroupName()
                });
            }
            countLabel.setText("Всего студентов: " + students.size());
        } catch (SQLException e) {
            showError("Не удалось загрузить данные: " + e.getMessage());
        }
    }

    // ===== add: добавить нового студента =====
    public void add() {
        Object[] data = showForm("Добавить студента", "", "", "", 0);
        if (data == null) return;

        try {
            dao.add((String) data[0], (int) data[1], (String) data[2], (int) data[3]);
            load();
        } catch (SQLException e) {
            showError("Не удалось добавить студента: " + e.getMessage());
        }
    }

    // ===== edit: изменить выбранного студента =====
    public void edit() {
        Student student = getSelectedStudent();
        if (student == null) return;

        Object[] data = showForm("Изменить студента (ID " + student.getId() + ")",
                student.getName(), String.valueOf(student.getAge()), student.getPhone(), student.getGroupId());
        if (data == null) return;

        try {
            dao.update(student.getId(), (String) data[0], (int) data[1], (String) data[2], (int) data[3]);
            load();
        } catch (SQLException e) {
            showError("Не удалось изменить студента: " + e.getMessage());
        }
    }

    // ===== delete: удалить выбранного студента =====
    public void delete() {
        Student student = getSelectedStudent();
        if (student == null) return;

        int answer = JOptionPane.showConfirmDialog(parent,
                "Удалить студента \"" + student.getName() + "\"?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            try {
                dao.delete(student.getId());
                load();
            } catch (SQLException e) {
                showError("Не удалось удалить студента: " + e.getMessage());
            }
        }
    }

    // ===================== Вспомогательные методы =====================

    // Студент, выбранный в таблице (или null с сообщением об ошибке)
    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Сначала выберите студента в таблице.");
            return null;
        }
        row = table.convertRowIndexToModel(row); // учитываем сортировку
        int id = (int) tableModel.getValueAt(row, 0);

        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        showError("Студент не найден. Обновите список.");
        return null;
    }

    // Форма добавления / изменения. Возвращает {имя, возраст, телефон, id группы} или null
    private Object[] showForm(String title, String name, String age, String phone, int groupId) {
        JTextField nameField = AppStyle.textField(name, 20);
        JTextField ageField = AppStyle.textField(age, 20);
        JTextField phoneField = AppStyle.textField(phone, 20);
        JComboBox<String> groupBox = new JComboBox<>();
        AppStyle.styleComboBox(groupBox);

        try {
            for (String g : dao.getGroups()) {
                groupBox.addItem(g);
                if (g.startsWith(groupId + " - ")) {
                    groupBox.setSelectedItem(g);
                }
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить группы: " + e.getMessage());
            return null;
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(AppStyle.label("Имя:"));
        form.add(nameField);
        form.add(AppStyle.label("Возраст:"));
        form.add(ageField);
        form.add(AppStyle.label("Телефон:"));
        form.add(phoneField);
        form.add(AppStyle.label("Группа:"));
        form.add(groupBox);

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String newName = nameField.getText().trim();
            String newPhone = phoneField.getText().trim();
            String ageText = ageField.getText().trim();

            if (newName.isEmpty() || newPhone.isEmpty() || ageText.isEmpty()) {
                showError("Заполните все поля.");
                continue;
            }

            int newAge;
            try {
                newAge = Integer.parseInt(ageText);
            } catch (NumberFormatException e) {
                showError("Возраст должен быть целым числом.");
                continue;
            }
            if (newAge < 7 || newAge > 100) {
                showError("Возраст должен быть от 7 до 100 лет.");
                continue;
            }

            if (groupBox.getSelectedItem() == null) {
                showError("Выберите группу.");
                continue;
            }
            int newGroupId = Integer.parseInt(((String) groupBox.getSelectedItem()).split(" - ")[0]);

            return new Object[]{newName, newAge, newPhone, newGroupId};
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
