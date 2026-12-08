package org.example.ui;

import org.example.service.StatsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Map;

// Страница «Статистика»: цифры обновляет фоновый поток AutoRefreshTask
public class StatsPanel extends JPanel {

    private final JLabel studentsValue = bigValue();
    private final JLabel groupsValue = bigValue();
    private final JLabel lessonsValue = bigValue();
    private final JLabel upcomingValue = bigValue();
    private final JLabel statusLabel = AppStyle.mutedLabel("Загрузка…");
    private final DefaultTableModel languageModel = new DefaultTableModel(new String[]{"Язык", "Студентов"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private Runnable onRefresh = () -> {};

    public StatsPanel(int intervalSeconds) {
        super(new BorderLayout(0, 12));
        AppStyle.stylePage(this);

        JButton refresh = AppStyle.primaryButton("Обновить");
        refresh.addActionListener(e -> {
            statusLabel.setText("Обновление…");
            onRefresh.run();
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(statusLabel);
        right.add(refresh);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(AppStyle.title("Статистика"), BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(card("Студентов", studentsValue));
        cards.add(card("Групп", groupsValue));
        cards.add(card("Занятий всего", lessonsValue));
        cards.add(card("Предстоящих занятий", upcomingValue));

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(cards, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTable table = new JTable(languageModel);
        AppStyle.styleTable(table);
        add(AppStyle.titledCard("Студенты по языкам", AppStyle.scrollPane(table)), BorderLayout.CENTER);
        add(AppStyle.mutedLabel("Данные обновляются в фоновом потоке каждые " + intervalSeconds
                + " секунд — окно при этом не зависает."), BorderLayout.SOUTH);
    }

    // Что делать по кнопке «Обновить» (разбудить фоновый поток)
    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh;
    }

    // Вызывается из потока интерфейса (через invokeLater в AutoRefreshTask)
    public void showStats(StatsService.Stats stats) {
        studentsValue.setText(String.valueOf(stats.students()));
        groupsValue.setText(String.valueOf(stats.groups()));
        lessonsValue.setText(String.valueOf(stats.lessons()));
        upcomingValue.setText(String.valueOf(stats.upcomingLessons()));

        languageModel.setRowCount(0);
        for (Map.Entry<String, Integer> entry : stats.studentsByLanguage().entrySet()) {
            languageModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
        statusLabel.setText("Обновлено в " + stats.updatedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    public void showError(String message) {
        statusLabel.setText("Ошибка обновления: " + message);
    }

    private static JLabel bigValue() {
        JLabel label = new JLabel("—");
        label.setFont(AppStyle.TITLE_FONT);
        label.setForeground(AppStyle.PRIMARY);
        return label;
    }

    private static JPanel card(String caption, JLabel value) {
        JPanel card = AppStyle.card(new BorderLayout(0, 4));
        card.add(AppStyle.mutedLabel(caption), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }
}
