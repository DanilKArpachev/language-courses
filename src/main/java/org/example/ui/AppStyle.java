package org.example.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

// Единое оформление всего приложения: цвета, шрифты и методы стилизации компонентов
public final class AppStyle {

    private AppStyle() {}

    // ===================== Цвета =====================
    public static final Color BACKGROUND     = new Color(240, 243, 247); // фон окна
    public static final Color CARD           = Color.WHITE;              // фон карточек
    public static final Color PRIMARY        = new Color(41, 98, 155);   // основной цвет
    public static final Color PRIMARY_HOVER  = new Color(31, 78, 128);
    public static final Color DANGER         = new Color(192, 57, 43);
    public static final Color TEXT           = new Color(33, 37, 41);    // цвет текста
    public static final Color TEXT_MUTED     = new Color(108, 117, 125);
    public static final Color TEXT_ON_DARK   = Color.WHITE;
    public static final Color SIDEBAR        = new Color(28, 40, 56);    // боковое меню
    public static final Color SIDEBAR_HOVER  = new Color(44, 62, 85);
    public static final Color SIDEBAR_ACTIVE = PRIMARY;
    public static final Color BORDER         = new Color(214, 220, 227);
    public static final Color TABLE_STRIPE   = new Color(247, 249, 252);
    public static final Color SELECTION      = new Color(207, 226, 245);

    // ===================== Шрифты =====================
    public static final String FONT_NAME = "Segoe UI";
    public static final Font TITLE_FONT    = new Font(FONT_NAME, Font.BOLD, 22);
    public static final Font SUBTITLE_FONT = new Font(FONT_NAME, Font.BOLD, 16);
    public static final Font TEXT_FONT     = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font BOLD_FONT     = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font SMALL_FONT    = new Font(FONT_NAME, Font.PLAIN, 12);

    // ===================== Размеры =====================
    public static final int PADDING = 16;
    public static final Dimension BUTTON_SIZE = new Dimension(120, 36);
    public static final int ROW_HEIGHT = 28;

    // ===================== Общие настройки =====================

    // Вызывается один раз при старте — задаёт стиль стандартных диалогов (JOptionPane)
    public static void applyGlobalDefaults() {
        UIManager.put("OptionPane.messageFont", TEXT_FONT);
        UIManager.put("OptionPane.buttonFont", TEXT_FONT);
        UIManager.put("Label.font", TEXT_FONT);
        UIManager.put("TextField.font", TEXT_FONT);
        UIManager.put("ComboBox.font", TEXT_FONT);
    }

    // ===================== Тексты и заголовки =====================

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TEXT_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    // ===================== Кнопки =====================

    // Основная кнопка (синяя)
    public static JButton primaryButton(String text) {
        return button(text, PRIMARY, PRIMARY_HOVER);
    }

    // Кнопка опасного действия (красная)
    public static JButton dangerButton(String text) {
        return button(text, DANGER, DANGER.darker());
    }

    private static JButton button(String text, Color bg, Color hover) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setForeground(TEXT_ON_DARK);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BUTTON_SIZE);
        addHover(button, bg, hover);
        return button;
    }

    // Кнопка пункта бокового меню
    public static JButton sidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(TEXT_FONT);
        button.setForeground(TEXT_ON_DARK);
        button.setBackground(SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!Boolean.TRUE.equals(button.getClientProperty("active"))) button.setBackground(SIDEBAR_HOVER);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (!Boolean.TRUE.equals(button.getClientProperty("active"))) button.setBackground(SIDEBAR);
            }
        });
        return button;
    }

    // Подсветка активного пункта меню
    public static void setSidebarActive(JButton button, boolean active) {
        button.putClientProperty("active", active);
        button.setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR);
        button.setFont(active ? BOLD_FONT : TEXT_FONT);
    }

    private static void addHover(JButton button, Color normal, Color hover) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { button.setBackground(hover); }
            @Override public void mouseExited(java.awt.event.MouseEvent e)  { button.setBackground(normal); }
        });
    }

    // ===================== Панели и карточки =====================

    // Фоновая панель страницы
    public static void stylePage(JComponent panel) {
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
    }

    // Белая карточка с рамкой и внутренними отступами
    public static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        styleCard(card);
        return card;
    }

    public static void styleCard(JComponent card) {
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(12, 14, 12, 14)));
    }

    // Карточка с заголовком сверху
    public static JPanel titledCard(String title, JComponent content) {
        JPanel card = card(new BorderLayout(0, 8));
        card.add(subtitle(title), BorderLayout.NORTH);
        content.setOpaque(false);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    public static void styleSidebar(JComponent sidebar) {
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
    }

    public static void styleHeader(JComponent header) {
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, PADDING, 12, PADDING));
    }

    // ===================== Таблицы =====================

    public static void styleTable(JTable table) {
        table.setFont(TEXT_FONT);
        table.setForeground(TEXT);
        table.setRowHeight(ROW_HEIGHT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(CARD);

        // чередование цвета строк
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(value instanceof Number ? CENTER : LEFT);
                if (!selected) setBackground(row % 2 == 0 ? CARD : TABLE_STRIPE);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);

        styleTableHeader(table.getTableHeader());
    }

    public static void styleTableHeader(JTableHeader header) {
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setFont(BOLD_FONT);
                setForeground(TEXT_ON_DARK);
                setBackground(PRIMARY);
                setHorizontalAlignment(CENTER);
                setBorder(new CompoundBorder(new LineBorder(PRIMARY_HOVER, 1), new EmptyBorder(0, 8, 0, 8)));
                return this;
            }
        });
    }

    // ===================== Поля ввода =====================

    public static void styleTextField(JTextField field) {
        field.setFont(TEXT_FONT);
        field.setForeground(TEXT);
        field.setCaretColor(PRIMARY);
        field.setBorder(inputBorder());
    }

    public static JTextField textField(String text, int columns) {
        JTextField field = new JTextField(text, columns);
        styleTextField(field);
        return field;
    }

    private static Border inputBorder() {
        return new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(5, 8, 5, 8));
    }

    // ===================== ComboBox, CheckBox, RadioButton =====================

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(TEXT_FONT);
        comboBox.setForeground(TEXT);
        comboBox.setBackground(CARD);
        comboBox.setBorder(new LineBorder(BORDER, 1, true));
        comboBox.setPreferredSize(new Dimension(Math.max(comboBox.getPreferredSize().width, 180), 32));
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(TEXT_FONT);
        checkBox.setForeground(TEXT);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
        checkBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleRadioButton(JRadioButton radioButton) {
        radioButton.setFont(TEXT_FONT);
        radioButton.setForeground(TEXT);
        radioButton.setOpaque(false);
        radioButton.setFocusPainted(false);
        radioButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ===================== Spinner, TextArea, ProgressBar =====================

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(TEXT_FONT);
        spinner.setBorder(new LineBorder(BORDER, 1, true));
        spinner.setPreferredSize(new Dimension(100, 32));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor de) {
            JFormattedTextField tf = de.getTextField();
            tf.setFont(TEXT_FONT);
            tf.setForeground(TEXT);
            tf.setBorder(new EmptyBorder(0, 6, 0, 6));
            tf.setHorizontalAlignment(JTextField.CENTER);
        }
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(TEXT_FONT);
        area.setForeground(TEXT);
        area.setCaretColor(PRIMARY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    public static void styleProgressBar(JProgressBar bar) {
        bar.setFont(SMALL_FONT);
        bar.setForeground(PRIMARY);
        bar.setBackground(TABLE_STRIPE);
        bar.setBorder(new LineBorder(BORDER, 1, true));
        bar.setStringPainted(true);
        bar.setPreferredSize(new Dimension(300, 22));
        // плоская отрисовка без системного «стекла»
        bar.setUI(new BasicProgressBarUI() {
            @Override protected Color getSelectionForeground() { return TEXT_ON_DARK; }
            @Override protected Color getSelectionBackground() { return TEXT; }
        });
    }

    // ===================== Вкладки и прокрутка =====================

    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(BOLD_FONT);
        tabs.setForeground(TEXT);
        tabs.setBackground(BACKGROUND);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                highlight = CARD;
                lightHighlight = BORDER;
                shadow = BORDER;
                darkShadow = BORDER;
                focus = CARD;
                tabInsets = new Insets(8, 18, 8, 18);
                contentBorderInsets = new Insets(1, 1, 1, 1);
            }

            @Override
            protected void paintTabBackground(Graphics g, int placement, int index,
                                              int x, int y, int w, int h, boolean selected) {
                g.setColor(selected ? PRIMARY : CARD);
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics, int index,
                                     String title, Rectangle textRect, boolean selected) {
                g.setFont(font);
                g.setColor(selected ? TEXT_ON_DARK : TEXT);
                ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int index,
                                               Rectangle iconRect, Rectangle textRect, boolean selected) {
                // без пунктирной рамки фокуса
            }
        });
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }

    public static JScrollPane scrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        styleScrollPane(scrollPane);
        return scrollPane;
    }
}
