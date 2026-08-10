package com.hotelnova.view;

import javax.swing.JOptionPane;

/**
 * View implementation using JOptionPane (Swing dialogs).
 * All user-facing messages are in Spanish as required.
 */
public class SwingView implements View {

    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "HotelNova",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error - HotelNova",
                JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public String askInput(String prompt) {
        String result = JOptionPane.showInputDialog(null, prompt, "HotelNova",
                JOptionPane.QUESTION_MESSAGE);
        return result != null ? result.trim() : "";
    }

    @Override
    public int getMenuChoice() {
        // choice is handled inside showMenu; this returns after showMenu stores the value
        // For JOptionPane menus we delegate entirely to showMenu
        return -1; // not used standalone
    }

    @Override
    public void showMenu(String[] options, String title) {
        // Used only for display — actual selection is done via showOptionMenu
    }

    /**
     * Displays an option menu and returns the 1-based index selected,
     * or -1 if the dialog was cancelled.
     */
    public int showOptionMenu(String[] options, String title) {
        Object selected = JOptionPane.showInputDialog(
                null,
                "Seleccione una opción:",
                title,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );
        if (selected == null) return -1;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(selected)) return i + 1;
        }
        return -1;
    }

    @Override
    public boolean confirm(String message) {
        int result = JOptionPane.showConfirmDialog(null, message, "Confirmar",
                JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }
}
