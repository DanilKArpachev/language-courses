package org.example.ui;

import org.example.model.Group;
import org.example.model.Teacher;
import org.example.service.DataChangeListener;
import org.example.service.GroupService;
import org.example.service.ValidationException;

import javax.swing.*;
import java.sql.SQLException;

// Страница «Группы»: таблица групп и CRUD через GroupService
public class GroupsPanel extends TablePage implements DataChangeListener {

    private final GroupService groupService;

    public GroupsPanel(GroupService groupService) {
        super("Группы", "ID", "Название", "Язык", "Уровень", "Преподаватель", "Студентов");
        this.groupService = groupService;
        groupService.addListener(this);   // Observer: после изменений таблица обновится сама

        JButton add = AppStyle.primaryButton("Add");
        JButton edit = AppStyle.primaryButton("Edit");
        JButton delete = AppStyle.dangerButton("Delete");
        JButton refresh = AppStyle.primaryButton("Refresh");
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            int id = selectedId("группу");
            if (id != -1) openForm(id);
        });
        delete.addActionListener(e -> deleteGroup());
        refresh.addActionListener(e -> reload());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
    }

    @Override
    public void onDataChanged() {
        reload();
    }

    @Override
    public void reload() {
        try {
            model.setRowCount(0);
            for (Group g : groupService.getAll()) {
                model.addRow(new Object[]{
                        g.getId(), g.getName(), g.getLanguage(), g.getLevel(),
                        g.getTeacherName(), g.getStudentsCount()
                });
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить группы: " + e.getMessage());
        }
    }

    // id == null — добавление, иначе изменение
    private void openForm(Integer id) {
        JTextField nameField = AppStyle.textField(id == null ? "" : (String) valueAt(id, 1), 18);
        JTextField languageField = AppStyle.textField(id == null ? "" : (String) valueAt(id, 2), 18);
        JComboBox<String> levelBox = new JComboBox<>(GroupService.LEVELS.toArray(new String[0]));
        JComboBox<Teacher> teacherBox = new JComboBox<>();
        AppStyle.styleComboBox(levelBox);
        AppStyle.styleComboBox(teacherBox);

        try {
            for (Teacher t : groupService.getTeachers()) {
                teacherBox.addItem(t);
                if (id != null && t.getName().equals(valueAt(id, 4))) teacherBox.setSelectedItem(t);
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить преподавателей: " + e.getMessage());
            return;
        }
        if (id != null) levelBox.setSelectedItem(valueAt(id, 3));

        String title = id == null ? "Новая группа" : "Изменить группу (ID " + id + ")";
        while (showForm(title,
                new String[]{"Название:", "Язык:", "Уровень:", "Преподаватель:"},
                new JComponent[]{nameField, languageField, levelBox, teacherBox})) {

            Teacher teacher = (Teacher) teacherBox.getSelectedItem();
            int teacherId = teacher == null ? 0 : teacher.getId();
            try {
                if (id == null) {
                    groupService.add(nameField.getText(), languageField.getText(),
                            (String) levelBox.getSelectedItem(), teacherId);
                } else {
                    groupService.update(id, nameField.getText(), languageField.getText(),
                            (String) levelBox.getSelectedItem(), teacherId);
                }
                return;
            } catch (ValidationException e) {
                showError(e.getMessage());          // форма откроется снова
            } catch (SQLException e) {
                showError("Ошибка базы данных: " + e.getMessage());
                return;
            }
        }
    }

    private void deleteGroup() {
        int id = selectedId("группу");
        if (id == -1) return;
        if (!confirm("Удалить группу «" + valueAt(id, 1) + "»?\nЕё занятия тоже будут удалены.")) return;
        try {
            groupService.delete(id);
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Ошибка базы данных: " + e.getMessage());
        }
    }
}
