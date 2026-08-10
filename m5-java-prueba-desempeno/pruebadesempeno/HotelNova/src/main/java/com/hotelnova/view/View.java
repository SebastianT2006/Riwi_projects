package com.hotelnova.view;

/**
 * View contract — decouples controllers from the UI implementation.
 */
public interface View {
    void    showMessage(String message);
    void    showError(String message);
    String  askInput(String prompt);
    int     getMenuChoice();
    void    showMenu(String[] options, String title);
    boolean confirm(String message);

    /**
     * Muestra un menu de opciones y retorna el índice 1-based seleccionado,
     * o -1 si el usuario cancela.
     */
    int showOptionMenu(String[] options, String title);
}
