package org.example.ui;

import org.example.model.Group;
import org.example.model.Student;
import org.example.service.DataChangeListener;
import org.example.service.GroupService;
import org.example.service.StudentService;
import org.example.service.ValidationException;
import org.example.thread.DataLoaderTask;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/**
 * Controller — связывает окно «Студенты» с сервисом.
 * Здесь только работа с интерфейсом: прочитать поля формы, показать сообщение, обновить таблицу.
 * Проверки и работа с базой — в StudentService.
 *
 * Controller подписан на StudentService (паттерн OBSERVER): когда данные меняются,
 * сервис сам вызывает onDataChanged(), и таблица перерисовывается.
 */
public class Controller implements DataChangeListener {

    private final StudentService studentService;
    private final GroupService groupService;

    private final Component parent;          // окно, над которым показываются диалоги
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JLabel countLabel;
    private final StudentFilterBar filterBar;

    public Controller(Component parent, JTable table, DefaultTableModel tableModel, JLabel countLabel,
                      StudentFilterBar filterBar, StudentService studentService, GroupService groupService) {
        this.parent = parent;
        this.table = table;
        this.tableModel = tableModel;
        this.countLabel = countLabel;
        this.filterBar = filterBar;
        this.studentService = studentService;
        this.groupService = groupService;

        studentService.addListener(this);         // подписываемся на изменения (Observer)
        filterBar.setOnChange(this::refreshTable); // поиск/фильтр/сортировка — сразу перерисовать
    }

    // ===== Observer: данные изменились → обновить список языков и таблицу =====
    @Override
    public void onDataChanged() {
        // Оповещение может прийти из фонового потока загрузки.
        // Менять таблицу можно только в потоке интерфейса (EDT) — переходим туда.
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::onDataChanged);
            return;
        }
        filterBar.setLanguages(studentService.getLanguages());
        refreshTable();
    }

    // Показать студентов с учётом поиска, языка и выбранной сортировки (Strategy)
    private void refreshTable() {
        java.util.List<Student> shown = studentService.search(
                filterBar.getSearchText(), filterBar.getLanguage(), filterBar.getStrategy());

        tableModel.setRowCount(0);
        for (Student s : shown) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getName(), s.getAge(), s.getPhone(), s.getGroupName(), s.getLanguage()
            });
        }
        countLabel.setText("Показано: " + shown.size() + " из " + studentService.count());
    }

    // ===== load: загрузить данные из базы В ФОНОВОМ ПОТОКЕ =====
    // Окно не зависает; таблицу обновит onDataChanged(), ошибку покажем в потоке интерфейса
    public void load() {
        countLabel.setText("Загрузка…");
        DataLoaderTask.start("students-loader",
                studentService::reload,
                () -> {},
                e -> {
                    countLabel.setText("");
                    showError("Не удалось загрузить данные: " + e.getMessage());
                });
    }

    // ===== add =====
    public void add() {
        showForm("Добавить студента", null);
    }

    // ===== edit =====
    public void edit() {
        Student student = getSelectedStudent();
        if (student != null) {
            showForm("Изменить студента (ID " + student.getId() + ")", student);
        }
    }

    // ===== delete =====
    public void delete() {
        Student student = getSelectedStudent();
        if (student == null) return;

        int answer = JOptionPane.showConfirmDialog(parent,
                "Удалить студента \"" + student.getName() + "\"?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            try {
                studentService.delete(student.getId());
            } catch (SQLException e) {
                showError("Не удалось удалить студента: " + e.getMessage());
            }
        }
    }

    // ===================== Вспомогательные методы =====================

    // Студент, выбранный в таблице — берём из кэша сервиса (Map) по ID
    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Сначала выберите студента в таблице.");
            return null;
        }
        row = table.convertRowIndexToModel(row); // учитываем сортировку
        int id = (int) tableModel.getValueAt(row, 0);

        Student student = studentService.findById(id);
        if (student == null) {
            showError("Студент не найден. Обновите список.");
        }
        return student;
    }

    // Форма добавления (student == null) или изменения
    private void showForm(String title, Student student) {
        JTextField nameField = AppStyle.textField(student == null ? "" : student.getName(), 20);
        JTextField ageField = AppStyle.textField(student == null ? "" : String.valueOf(student.getAge()), 20);
        JTextField phoneField = AppStyle.textField(student == null ? "" : student.getPhone(), 20);
        JComboBox<Group> groupBox = new JComboBox<>();   // в списке — объекты Group (их toString)
        AppStyle.styleComboBox(groupBox);

        try {
            for (Group g : groupService.getAll()) {
                groupBox.addItem(g);
                if (student != null && g.getId() == student.getGroupId()) {
                    groupBox.setSelectedItem(g);
                }
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить группы: " + e.getMessage());
            return;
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
                return; // отмена
            }

            // Перевод текста из поля в число — это работа интерфейса
            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
            } catch (NumberFormatException e) {
                showError("Возраст должен быть целым числом.");
                continue;
            }
            Group group = (Group) groupBox.getSelectedItem();
            int groupId = group == null ? 0 : group.getId();

            try {
                if (student == null) {
                    studentService.add(nameField.getText(), age, phoneField.getText(), groupId);
                } else {
                    studentService.update(student.getId(), nameField.getText(), age, phoneField.getText(), groupId);
                }
                return; // успех — таблицу обновит onDataChanged()
            } catch (ValidationException e) {
                showError(e.getMessage());   // бизнес-правило нарушено — форма откроется снова
            } catch (SQLException e) {
                showError("Ошибка базы данных: " + e.getMessage());
                return;
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
