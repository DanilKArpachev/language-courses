package org.example.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ComponentsPanel extends JPanel {

    private final JComboBox<String> languageBox = new JComboBox<>(
            new String[]{"— не выбран —", "Английский", "Немецкий", "Французский", "Испанский", "Китайский"});

    private final JRadioButton beginnerRadio = new JRadioButton("Начальный (A1–A2)");
    private final JRadioButton middleRadio   = new JRadioButton("Средний (B1–B2)");
    private final JRadioButton advancedRadio = new JRadioButton("Продвинутый (C1–C2)");
    private final ButtonGroup levelGroup = new ButtonGroup();

    private final JCheckBox onlineCheck    = new JCheckBox("Онлайн-занятия");
    private final JCheckBox speakingCheck  = new JCheckBox("Разговорный клуб");
    private final JCheckBox certificateCheck = new JCheckBox("Подготовка к экзамену");

    private final JSpinner lessonsSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 7, 1));

    private final JTextArea commentArea = new JTextArea(8, 30);

    private final JProgressBar progressBar = new JProgressBar(0, 100);


    private final JTabbedPane tabs = new JTabbedPane();

    public ComponentsPanel() {
        super(new BorderLayout(0, 12));
        AppStyle.stylePage(this);

        // ===== Заголовок =====
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(AppStyle.title("Запись на курс"), BorderLayout.NORTH);
        header.add(AppStyle.mutedLabel("Демонстрация компонентов Swing: ComboBox, CheckBox, RadioButton, "
                + "Spinner, TextArea, ProgressBar, TabbedPane"), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // ===== Вкладки =====
        AppStyle.styleTabbedPane(tabs);
        tabs.addTab("Курс", createCourseTab());
        tabs.addTab("Опции", createOptionsTab());
        tabs.addTab("Комментарий", createCommentTab());
        add(tabs, BorderLayout.CENTER);

        // ===== Низ: прогресс + кнопки =====
        add(createFooter(), BorderLayout.SOUTH);

        installProgressListeners();
        updateProgress();
    }

    // ---------- Вкладка «Курс»: язык, уровень, занятия ----------
    private JPanel createCourseTab() {
        AppStyle.styleComboBox(languageBox);
        AppStyle.styleSpinner(lessonsSpinner);

        JPanel levelPanel = new JPanel();
        levelPanel.setLayout(new BoxLayout(levelPanel, BoxLayout.Y_AXIS));
        for (JRadioButton rb : new JRadioButton[]{beginnerRadio, middleRadio, advancedRadio}) {
            AppStyle.styleRadioButton(rb);
            levelGroup.add(rb);
            levelPanel.add(rb);
        }

        JPanel languageRow = new JPanel(new BorderLayout());
        languageRow.add(languageBox, BorderLayout.NORTH); // растягивается по ширине карточки
        JPanel lessonsRow = row(lessonsSpinner, AppStyle.mutedLabel("  от 1 до 7"));

        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 0));
        grid.setOpaque(false);
        grid.add(AppStyle.titledCard("Язык", languageRow));
        grid.add(AppStyle.titledCard("Уровень", levelPanel));
        grid.add(AppStyle.titledCard("Занятий в неделю", lessonsRow));

        return tabContent(grid);
    }

    // ---------- Вкладка «Опции»: флажки ----------
    private JPanel createOptionsTab() {
        JPanel options = new JPanel();
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        for (JCheckBox cb : new JCheckBox[]{onlineCheck, speakingCheck, certificateCheck}) {
            AppStyle.styleCheckBox(cb);
            options.add(cb);
            options.add(Box.createVerticalStrut(4));
        }
        return tabContent(AppStyle.titledCard("Дополнительные опции (можно выбрать несколько)", options));
    }

    // ---------- Вкладка «Комментарий»: текстовая область ----------
    private JPanel createCommentTab() {
        AppStyle.styleTextArea(commentArea);
        JScrollPane scroll = AppStyle.scrollPane(commentArea);
        return tabContent(AppStyle.titledCard("Пожелания и комментарий", scroll));
    }

    // ---------- Футер: прогресс и кнопки ----------
    private JPanel createFooter() {
        AppStyle.styleProgressBar(progressBar);

        JPanel progressPanel = new JPanel(new BorderLayout(10, 0));
        progressPanel.setOpaque(false);
        progressPanel.add(AppStyle.label("Заполнено:"), BorderLayout.WEST);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        JButton resetButton = AppStyle.dangerButton("Reset");
        JButton submitButton = AppStyle.primaryButton("Submit");
        resetButton.addActionListener(e -> reset());
        submitButton.addActionListener(e -> submit());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(resetButton);
        buttons.add(submitButton);

        JPanel footer = AppStyle.card(new BorderLayout(16, 0));
        footer.add(progressPanel, BorderLayout.CENTER);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    // ===================== Submit =====================
    private void submit() {
        String language = languageBox.getSelectedIndex() > 0 ? (String) languageBox.getSelectedItem() : "не выбран";
        String level = beginnerRadio.isSelected() ? beginnerRadio.getText()
                : middleRadio.isSelected() ? middleRadio.getText()
                : advancedRadio.isSelected() ? advancedRadio.getText() : "не выбран";

        List<String> options = new ArrayList<>();
        if (onlineCheck.isSelected()) options.add(onlineCheck.getText());
        if (speakingCheck.isSelected()) options.add(speakingCheck.getText());
        if (certificateCheck.isSelected()) options.add(certificateCheck.getText());

        String comment = commentArea.getText().trim();

        String message = "Язык: " + language + "\n"
                + "Уровень: " + level + "\n"
                + "Занятий в неделю: " + lessonsSpinner.getValue() + "\n"
                + "Опции: " + (options.isEmpty() ? "нет" : String.join(", ", options)) + "\n"
                + "Комментарий: " + (comment.isEmpty() ? "—" : comment) + "\n"
                + "Заполнено: " + progressBar.getValue() + "%";

        JTextArea result = new JTextArea(message);
        AppStyle.styleTextArea(result);
        result.setEditable(false);
        result.setOpaque(false);
        result.setColumns(32);

        JOptionPane.showMessageDialog(this, result, "Данные анкеты", JOptionPane.INFORMATION_MESSAGE);
    }

    private void reset() {
        languageBox.setSelectedIndex(0);
        levelGroup.clearSelection();
        lessonsSpinner.setValue(2);
        onlineCheck.setSelected(false);
        speakingCheck.setSelected(false);
        certificateCheck.setSelected(false);
        commentArea.setText("");
        tabs.setSelectedIndex(0);
        updateProgress();
    }

    // ===================== Прогресс заполнения =====================

    private void installProgressListeners() {
        languageBox.addActionListener(e -> updateProgress());
        for (AbstractButton b : new AbstractButton[]{beginnerRadio, middleRadio, advancedRadio,
                onlineCheck, speakingCheck, certificateCheck}) {
            b.addActionListener(e -> updateProgress());
        }
        lessonsSpinner.addChangeListener(e -> updateProgress());
        commentArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { updateProgress(); }
            @Override public void removeUpdate(DocumentEvent e)  { updateProgress(); }
            @Override public void changedUpdate(DocumentEvent e) { updateProgress(); }
        });
    }

    // 4 раздела по 25%: язык, уровень, опции, комментарий
    private void updateProgress() {
        int filled = 0;
        if (languageBox.getSelectedIndex() > 0) filled++;
        if (levelGroup.getSelection() != null) filled++;
        if (onlineCheck.isSelected() || speakingCheck.isSelected() || certificateCheck.isSelected()) filled++;
        if (!commentArea.getText().isBlank()) filled++;
        progressBar.setValue(filled * 25);
    }

    // ===================== Вспомогательные =====================

    private static JPanel row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        for (JComponent c : components) row.add(c);
        return row;
    }

    private static JPanel tabContent(JComponent content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppStyle.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(content, BorderLayout.NORTH);
        return panel;
    }
}
