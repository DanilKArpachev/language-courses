package org.example;

import org.example.ui.AppStyle;
import org.example.ui.Dashboard;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppStyle.applyGlobalDefaults();
            new Dashboard().setVisible(true);
        });
    }
}
