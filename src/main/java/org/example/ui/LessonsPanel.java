package org.example.ui;

import org.example.model.Group;
import org.example.model.Lesson;
import org.example.service.DataChangeListener;
import org.example.service.GroupService;
import org.example.service.LessonService;
import org.example.service.ValidationException;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Страница «Занятия»: расписание, фильтр по группе и CRUD через LessonService
public class LessonsPanel extends TablePage implements DataChangeListener {

    private final LessonService lessonService;
    private final GroupService groupService;
    private final JComboBox<Object> groupFilter = new JComboBox<>();
    private static final String ALL_GROUPS = "Все группы";

    public LessonsPanel(LessonService lessonService, GroupService groupService) {
        super("Занятия", "ID", "Дата", "Группа", "Тема", "Кабинет");
        this.lessonService = lessonService;
        this.groupService = groupService;
        lessonService.addListener(this);   // Observer

        AppStyle.styleComboBox(groupFilter);
        groupFilter.addActionListener(e -> fillTable());
        headerRight.add(AppStyle.label("Группа:"));
        headerRight.add(groupFilter);

        JButton add = AppStyle.primaryButton("Add");
        JButton edit = AppStyle.primaryButton("Edit");
        JButton delete = AppStyle.dangerButton("Delete");
        JButton refresh = AppStyle.primaryButton("Refresh");
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> {
            int id = selectedId("занятие");
            if (id != -1) openForm(id);
        });
        delete.addActionListener(e -> deleteLesson());
        refresh.addActionListener(e -> reload());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
    }

    @Override
    public void onDataChanged() {
        fillTable();
    }

    // Обновить список групп в фильтре и таблицу
    @Override
    public void reload() {
        try {
            Object selected = groupFilter.getSelectedItem();
            groupFilter.removeAllItems();
            groupFilter.addItem(ALL_GROUPS);
            for (Group g : groupService.getAll()) {
                groupFilter.addItem(g);
                if (selected instanceof Group sg && sg.getId() == g.getId()) groupFilter.setSelectedItem(g);
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить группы: " + e.getMessage());
        }
        fillTable();
    }

    private void fillTable() {
        Object selected = groupFilter.getSelectedItem();
        int groupId = selected instanceof Group g ? g.getId() : 0;
        try {
            model.setRowCount(0);
            for (Lesson l : lessonService.getByGroup(groupId)) {
                model.addRow(new Object[]{l.getId(), l.getDate(), l.getGroupName(), l.getTopic(), l.getRoom()});
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить занятия: " + e.getMessage());
        }
    }

    private void openForm(Integer id) {
        JComboBox<Group> groupBox = new JComboBox<>();
        AppStyle.styleComboBox(groupBox);
        try {
            for (Group g : groupService.getAll()) {
                groupBox.addItem(g);
                if (id != null && g.getName().equals(valueAt(id, 2))) groupBox.setSelectedItem(g);
            }
        } catch (SQLException e) {
            showError("Не удалось загрузить группы: " + e.getMessage());
            return;
        }
        JTextField dateField = AppStyle.textField(id == null ? LocalDate.now().toString() : String.valueOf(valueAt(id, 1)), 18);
        JTextField topicField = AppStyle.textField(id == null ? "" : (String) valueAt(id, 3), 18);
        JTextField roomField = AppStyle.textField(id == null ? "" : (String) valueAt(id, 4), 18);

        String title = id == null ? "Новое занятие" : "Изменить занятие (ID " + id + ")";
        while (showForm(title,
                new String[]{"Группа:", "Дата (ГГГГ-ММ-ДД):", "Тема:", "Кабинет:"},
                new JComponent[]{groupBox, dateField, topicField, roomField})) {

            // Разбор даты из текста — работа интерфейса
            LocalDate date;
            try {
                date = LocalDate.parse(dateField.getText().trim());
            } catch (DateTimeParseException e) {
                showError("Дата должна быть в формате ГГГГ-ММ-ДД, например " + LocalDate.now());
                continue;
            }
            Group group = (Group) groupBox.getSelectedItem();
            int groupId = group == null ? 0 : group.getId();
            try {
                if (id == null) lessonService.add(groupId, date, topicField.getText(), roomField.getText());
                else lessonService.update(id, groupId, date, topicField.getText(), roomField.getText());
                return;
            } catch (ValidationException e) {
                showError(e.getMessage());
            } catch (SQLException e) {
                showError("Ошибка базы данных: " + e.getMessage());
                return;
            }
        }
    }

    private void deleteLesson() {
        int id = selectedId("занятие");
        if (id == -1) return;
        if (!confirm("Удалить занятие «" + valueAt(id, 3) + "»?")) return;
        try {
            lessonService.delete(id);
        } catch (SQLException e) {
            showError("Ошибка базы данных: " + e.getMessage());
        }
    }
}
