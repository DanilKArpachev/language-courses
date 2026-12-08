package org.example.ui;

import org.example.service.GroupService;
import org.example.service.LessonService;
import org.example.service.StatsService;
import org.example.service.StudentService;
import org.example.thread.AutoRefreshTask;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

// Главное окно: боковое меню + страницы «Студенты», «Группы», «Занятия», «Компоненты».
// Здесь только интерфейс и обработчики кнопок — CRUD-логика в Controller.
public class Dashboard extends JFrame {

    private static final String PAGE_STUDENTS = "Студенты";
    private static final String PAGE_GROUPS = "Группы";
    private static final String PAGE_LESSONS = "Занятия";
    private static final String PAGE_STATS = "Статистика";
    private static final String PAGE_COMPONENTS = "Компоненты";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    // Пункты меню: название страницы → кнопка (LinkedHashMap сохраняет порядок пунктов)
    private final Map<String, JButton> menu = new LinkedHashMap<>();
    // Что сделать при открытии страницы: название → действие (обновить данные)
    private final Map<String, Runnable> onOpen = new LinkedHashMap<>();

    private final Controller controller;

    // Сервисы приходят снаружи (из Main) — окно не создаёт их само
    public Dashboard(StudentService studentService, GroupService groupService,
                     LessonService lessonService, StatsService statsService) {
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

        GroupsPanel groupsPanel = new GroupsPanel(groupService);
        LessonsPanel lessonsPanel = new LessonsPanel(lessonService, groupService);

        // ===== Статистика + фоновый поток автообновления (каждые 30 секунд) =====
        StatsPanel statsPanel = new StatsPanel(30);
        AutoRefreshTask autoRefresh = new AutoRefreshTask(statsService, 30,
                statsPanel::showStats, statsPanel::showError);
        statsPanel.setOnRefresh(autoRefresh::refreshNow);
        autoRefresh.start();

        // При закрытии окна останавливаем фоновый поток
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                autoRefresh.stop();
            }
        });

        // ===== Страницы =====
        addPage(PAGE_STUDENTS, createStudentsPage(table, countLabel, filterBar), controller::load);
        addPage(PAGE_GROUPS, groupsPanel, groupsPanel::reload);
        addPage(PAGE_LESSONS, lessonsPanel, lessonsPanel::reload);
        addPage(PAGE_STATS, statsPanel, autoRefresh::refreshNow);
        addPage(PAGE_COMPONENTS, new ComponentsPanel(), () -> {});

        add(createSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        showPage(PAGE_STUDENTS);
    }

    private void addPage(String name, JComponent page, Runnable whenOpened) {
        content.add(page, name);
        menu.put(name, AppStyle.sidebarButton(name));
        onOpen.put(name, whenOpened);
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

        sidebar.add(logo);
        for (Map.Entry<String, JButton> item : menu.entrySet()) {   // перебор Map
            item.getValue().addActionListener(e -> showPage(item.getKey()));
            sidebar.add(item.getValue());
        }
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    // Показать страницу, подсветить пункт меню и загрузить свежие данные
    private void showPage(String page) {
        cardLayout.show(content, page);
        for (Map.Entry<String, JButton> item : menu.entrySet()) {
            AppStyle.setSidebarActive(item.getValue(), item.getKey().equals(page));
        }
        onOpen.get(page).run();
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
