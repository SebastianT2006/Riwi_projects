package com.hotelnova.view;

import java.util.Scanner;

/**
 * View implementation using the standard console (System.in / System.out).
 * Todas las interacciones con el usuario son por terminal.
 */
public class ConsoleView implements View {

    private static final String BORDER  = "═".repeat(55);
    private static final String DIVIDER = "─".repeat(55);
    private final Scanner scanner = new Scanner(System.in);

    // ── Mensajes ──────────────────────────────────────────────────

    @Override
    public void showMessage(String message) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println(message);
        System.out.println(DIVIDER);
    }

    @Override
    public void showError(String message) {
        System.out.println();
        System.out.println("⚠  ERROR: " + message);
    }

    // ── Entrada ───────────────────────────────────────────────────

    @Override
    public String askInput(String prompt) {
        System.out.print("  » " + prompt + " ");
        String line = scanner.nextLine();
        return line != null ? line.trim() : "";
    }

    @Override
    public boolean confirm(String message) {
        System.out.println();
        System.out.println("  " + message);
        System.out.print("  » Confirmar [s/n]: ");
        String resp = scanner.nextLine().trim().toLowerCase();
        return resp.equals("s") || resp.equals("si") || resp.equals("sí");
    }

    // ── Menu ──────────────────────────────────────────────────────

    @Override
    public void showMenu(String[] options, String title) {
        System.out.println();
        System.out.println(BORDER);
        System.out.printf("  %s%n", title.toUpperCase());
        System.out.println(BORDER);
        for (int i = 0; i < options.length; i++) {
            System.out.printf("  [%d] %s%n", i + 1, options[i]);
        }
        System.out.println(BORDER);
    }

    @Override
    public int getMenuChoice() {
        System.out.print("  » Seleccione una opción: ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return choice;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Muestra el menu y lee la opción del usuario.
     * Retorna el índice 1-based, o -1 si escribe 0 o entrada inválida.
     */
    @Override
    public int showOptionMenu(String[] options, String title) {
        while (true) {
            showMenu(options, title);
            System.out.print("  » Opción (0 para cancelar/volver): ");
            String line = scanner.nextLine().trim();
            if (line.equals("0")) return -1;
            try {
                int choice = Integer.parseInt(line);
                if (choice >= 1 && choice <= options.length) {
                    return choice;
                }
                System.out.println("  Opción inválida. Ingrese un numero entre 1 y " + options.length + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Entrada inválida. Ingrese un numero.");
            }
        }
    }
}
