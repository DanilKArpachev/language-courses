package org.example.ui;

import org.example.service.GroupService;
import org.example.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Главное окно: боковое меню + страницы «Студенты» и «Компоненты».
// Здесь только интерфейс и обработчики кнопок — CRUD-логика в Controller.
public class Dashboard extends JFrame {

    private static final String PAGE_STUDENTS = "students";
    private static final String PAGE_COMPONENTS = "components";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final JButton studentsMenu = AppStyle.sidebarButton("Студенты");
    private final JButton componentsMenu = AppStyle.sidebarButton("Компоненты");

    private final Controller controller;

    // Сервисы приходят снаружи (из Main) — окно не создаёт их само
    public Dashboard(StudentService studentService, GroupService groupService) {
        setTitle("Курсы иностранных языков");
        setSize(1000, 600);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppStyle.BACKGROUND);

        // ===== Таблица студентов =====
        String[] columns = {"ID", "Имя", "Возраст", "Телефон", "Группа", "Язык"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // редактирование только через форму
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return (column == 0 || column == 2) ? Integer.class : String.class;
            }
        };
        JTable table = new JTable(tableModel);
        AppStyle.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Порядок строк задаёт выбранная стратегия сортировки (Strategy), поэтому
        // встроенную сортировку по клику на заголовок не включаем

        JLabel countLabel = AppStyle.mutedLabel("");
        StudentFilterBar filterBar = new StudentFilterBar();
        controller = new Controller(this, table, tableModel, countLabel, filterBar, studentService, groupService);

        // ===== Разметка окна =====
        add(createSidebar(), BorderLayout.WEST);
        content.add(createStudentsPage(table, countLabel, filterBar), PAGE_STUDENTS);
        content.add(new ComponentsPanel(), PAGE_COMPONENTS);
        add(content, BorderLayout.CENTER);

        showPage(PAGE_STUDENTS);
        controller.load();
    }

    // ---------- Боковое меню ----------
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        AppStyle.styleSidebar(sidebar);

        JLabel logo = new JLabel("<html>Language<br>Courses</html>");
        logo.setFont(AppStyle.SUBTITLE_FONT);
        logo.setForeground(AppStyle.TEXT_ON_DARK);
        logo.setBorder(BorderFactory.createEmptyBorder(20, 20, 24, 20));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        studentsMenu.addActionListener(e -> showPage(PAGE_STUDENTS));
        componentsMenu.addActionListener(e -> showPage(PAGE_COMPONENTS));

        sidebar.add(logo);
        sidebar.add(studentsMenu);
        sidebar.add(componentsMenu);
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void showPage(String page) {
        cardLayout.show(content, page);
        AppStyle.setSidebarActive(studentsMenu, PAGE_STUDENTS.equals(page));
        AppStyle.setSidebarActive(componentsMenu, PAGE_COMPONENTS.equals(page));
    }

    // ---------- Страница «Студенты» ----------
    private JPanel createStudentsPage(JTable table, JLabel countLabel, StudentFilterBar filterBar) {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        AppStyle.stylePage(page);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(AppStyle.title("Студенты"), BorderLayout.WEST);
        titleRow.add(countLabel, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(titleRow, BorderLayout.NORTH);
        header.add(filterBar, BorderLayout.SOUTH);   // поиск, язык, сортировка
        page.add(header, BorderLayout.NORTH);

        page.add(AppStyle.scrollPane(table), BorderLayout.CENTER);

        // кнопки вызывают методы контроллера
        JButton addButton = AppStyle.primaryButton("Add");
        JButton editButton = AppStyle.primaryButton("Edit");
        JButton deleteButton = AppStyle.dangerButton("Delete");
        JButton refreshButton = AppStyle.primaryButton("Refresh");

        addButton.addActionListener(e -> controller.add());
        editButton.addActionListener(e -> controller.edit());
        deleteButton.addActionListener(e -> controller.delete());
        refreshButton.addActionListener(e -> controller.load());

        JPanel buttons = AppStyle.card(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        page.add(buttons, BorderLayout.SOUTH);

        return page;
    }
}
