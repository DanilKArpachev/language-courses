package org.example.ui;

import org.example.service.sort.SortStrategy;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Set;

// Панель поиска, фильтра по языку и выбора сортировки над таблицей студентов
public class StudentFilterBar extends JPanel {

    private static final String ALL_LANGUAGES = "Все языки";

    private final JTextField searchField = AppStyle.textField("", 16);
    private final JComboBox<String> languageBox = new JComboBox<>();
    private final JComboBox<SortStrategy> sortBox = new JComboBox<>();
    private Runnable onChange = () -> {};
    private boolean updating = false;   // чтобы не срабатывать, пока сами меняем список языков

    public StudentFilterBar() {
        super(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setOpaque(false);

        AppStyle.styleComboBox(languageBox);
        AppStyle.styleComboBox(sortBox);
        languageBox.addItem(ALL_LANGUAGES);
        for (SortStrategy strategy : SortStrategy.all()) {
            sortBox.addItem(strategy);
        }
        JButton reset = AppStyle.primaryButton("Сброс");

        add(AppStyle.label("Поиск:"));
        add(searchField);
        add(AppStyle.label("Язык:"));
        add(languageBox);
        add(AppStyle.label("Сортировка:"));
        add(sortBox);
        add(reset);

        // Любое изменение → сообщаем контроллеру
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { fire(); }
            @Override public void removeUpdate(DocumentEvent e)  { fire(); }
            @Override public void changedUpdate(DocumentEvent e) { fire(); }
        });
        languageBox.addActionListener(e -> fire());
        sortBox.addActionListener(e -> fire());
        reset.addActionListener(e -> {
            searchField.setText("");
            languageBox.setSelectedIndex(0);
            sortBox.setSelectedIndex(0);
        });
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    private void fire() {
        if (!updating) onChange.run();
    }

    // Обновить список языков, сохранив выбранный
    public void setLanguages(Set<String> languages) {
        updating = true;
        Object selected = languageBox.getSelectedItem();
        languageBox.removeAllItems();
        languageBox.addItem(ALL_LANGUAGES);
        for (String language : languages) {
            languageBox.addItem(language);
        }
        languageBox.setSelectedItem(languages.contains(selected) ? selected : ALL_LANGUAGES);
        updating = false;
    }

    public String getSearchText() {
        return searchField.getText();
    }

    // null — «Все языки»
    public String getLanguage() {
        Object selected = languageBox.getSelectedItem();
        return selected == null || ALL_LANGUAGES.equals(selected) ? null : (String) selected;
    }

    public SortStrategy getStrategy() {
        return (SortStrategy) sortBox.getSelectedItem();
    }
}
