package org.example;

import org.example.repository.RepositoryFactory;
import org.example.service.GroupService;
import org.example.service.StudentService;
import org.example.ui.AppStyle;
import org.example.ui.Dashboard;

import javax.swing.SwingUtilities;

// Точка входа: здесь собираются все части приложения
// (репозитории из фабрики → сервисы → окно)
public class Main {
    public static void main(String[] args) {
        StudentService studentService = new StudentService(RepositoryFactory.createStudentRepository());
        GroupService groupService = new GroupService(RepositoryFactory.createGroupRepository());

        SwingUtilities.invokeLater(() -> {
            AppStyle.applyGlobalDefaults();
            new Dashboard(studentService, groupService).setVisible(true);
        });
    }
}
