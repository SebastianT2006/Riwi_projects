package com.huellassanas.view.console;

import com.huellassanas.controller.*;
import com.huellassanas.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Vista de Consola.
 *
 * REGLA MVC: esta clase SOLO habla con Controladores.
 * Nunca importa ni usa DAOs ni Services directamente.
 * El mismo núcleo de negocio que usa la vista Swing.
 */
public class ConsoleView {

    private final AuthController          authCtrl;
    private final ClienteController       clienteCtrl;
    private final MascotaController       mascotaCtrl;
    private final CitaController          citaCtrl;
    private final HistorialMedicoController historialCtrl;

    private final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter D_FMT  = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ConsoleView(AuthController authCtrl, ClienteController clienteCtrl,
                       MascotaController mascotaCtrl, CitaController citaCtrl,
                       HistorialMedicoController historialCtrl) {
        this.authCtrl     = authCtrl;
        this.clienteCtrl  = clienteCtrl;
        this.mascotaCtrl  = mascotaCtrl;
        this.citaCtrl     = citaCtrl;
        this.historialCtrl = historialCtrl;
    }

    public void iniciar() {
        System.out.println("============================================");
        System.out.println("  Clínica Veterinaria HUELLAS SANAS");
        System.out.println("  Sistema de Gestión Interno v1.0");
        System.out.println("============================================");

        if (!loginFlow()) return;

        boolean salir = false;
        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerInt("Elige una opción: ");
            switch (opcion) {
                case 1  -> menuClientes();
                case 2  -> menuMascotas();
                case 3  -> menuCitas();
                case 4  -> menuHistorial();
                case 0  -> { authCtrl.cerrarSesion(); salir = true; }
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("Sesión cerrada. ¡Hasta pronto!");
    }

    // ===== LOGIN =====
    private boolean loginFlow() {
        System.out.println("\n--- Inicio de Sesión ---");
        for (int intentos = 0; intentos < 3; intentos++) {
            String email = leerString("Email: ");
            String pass  = leerString("Contraseña: ");
            try {
                Usuario u = authCtrl.login(email, pass);
                System.out.println("✓ Bienvenido/a, " + u.getNombre() + " [" + u.getRol() + "]");
                return true;
            } catch (Exception e) {
                System.out.println("✗ " + e.getMessage() + " (" + (intentos + 1) + "/3 intentos)");
            }
        }
        System.out.println("Demasiados intentos fallidos. Cerrando aplicación.");
        return false;
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n====== MENÚ PRINCIPAL ======");
        System.out.println("1. Gestión de Clientes");
        System.out.println("2. Gestión de Mascotas");
        System.out.println("3. Gestión de Citas");
        System.out.println("4. Historial Médico");
        System.out.println("0. Cerrar sesión");
        System.out.println("============================");
    }

    // ===== CLIENTES =====
    private void menuClientes() {
        System.out.println("\n--- Clientes ---");
        System.out.println("1. Registrar cliente");
        System.out.println("2. Listar clientes");
        System.out.println("3. Buscar por nombre");
        System.out.println("0. Volver");
        int op = leerInt("> ");
        switch (op) {
            case 1 -> registrarCliente();
            case 2 -> listarClientes();
            case 3 -> buscarCliente();
        }
    }

    private void registrarCliente() {
        System.out.println("\n>> Nuevo Cliente");
        Cliente c = new Cliente();
        c.setNombre(leerString("Nombre: "));
        c.setApellido(leerString("Apellido: "));
        c.setTelefono(leerString("Teléfono: "));
        c.setEmail(leerString("Email: "));
        c.setDireccion(leerString("Dirección: "));
        try {
            Cliente saved = clienteCtrl.guardar(c);
            System.out.println("✓ Cliente registrado con ID: " + saved.getId());
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private void listarClientes() {
        List<Cliente> lista = clienteCtrl.listarTodos();
        if (lista.isEmpty()) { System.out.println("No hay clientes registrados."); return; }
        System.out.println("\n--- Lista de Clientes ---");
        lista.forEach(c -> System.out.printf("[%d] %s | %s | %s%n",
            c.getId(), c.getNombreCompleto(), c.getTelefono(), c.getEmail()));
    }

    private void buscarCliente() {
        String nombre = leerString("Nombre a buscar: ");
        List<Cliente> lista = clienteCtrl.buscarPorNombre(nombre);
        lista.forEach(c -> System.out.printf("[%d] %s%n", c.getId(), c.getNombreCompleto()));
        if (lista.isEmpty()) System.out.println("Sin resultados.");
    }

    // ===== MASCOTAS =====
    private void menuMascotas() {
        System.out.println("\n--- Mascotas ---");
        System.out.println("1. Registro Integral (mascota + primera cita)");
        System.out.println("2. Registrar mascota simple");
        System.out.println("3. Listar mascotas");
        System.out.println("0. Volver");
        int op = leerInt("> ");
        switch (op) {
            case 1 -> registroIntegral();
            case 2 -> registrarMascota();
            case 3 -> listarMascotas();
        }
    }

    private void registroIntegral() {
        System.out.println("\n>> Registro Integral: Mascota + Primera Cita");
        Mascota m = pedirDatosMascota();
        int vetId      = leerInt("ID del veterinario: ");
        String fechaStr = leerString("Fecha y hora cita (dd/MM/yyyy HH:mm): ");
        String motivo  = leerString("Motivo de la cita: ");
        try {
            LocalDateTime fechaHora = LocalDateTime.parse(fechaStr, DT_FMT);
            Mascota saved = mascotaCtrl.registroIntegral(m, vetId, fechaHora, motivo);
            System.out.println("✓ Registro Integral exitoso. Mascota ID: " + saved.getId());
        } catch (DateTimeParseException e) {
            System.out.println("✗ Formato de fecha incorrecto. Usa: dd/MM/yyyy HH:mm");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private void registrarMascota() {
        Mascota m = pedirDatosMascota();
        try {
            Mascota saved = mascotaCtrl.guardar(m);
            System.out.println("✓ Mascota registrada con ID: " + saved.getId());
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private Mascota pedirDatosMascota() {
        System.out.println("\n>> Datos de la Mascota");
        Mascota m = new Mascota();
        m.setClienteId(leerInt("ID del cliente (dueño): "));
        m.setNombre(leerString("Nombre mascota: "));
        m.setEspecie(leerString("Especie (Perro/Gato/Ave/otro): "));
        m.setRaza(leerString("Raza: "));
        String fechaStr = leerString("Fecha nacimiento (dd/MM/yyyy, Enter para omitir): ");
        if (!fechaStr.isBlank()) {
            try { m.setFechaNacimiento(LocalDate.parse(fechaStr, D_FMT)); }
            catch (DateTimeParseException ignored) { System.out.println("Fecha omitida."); }
        }
        String sexo = leerString("Sexo (M/F): ").toUpperCase();
        m.setSexo(sexo.isEmpty() ? ' ' : sexo.charAt(0));
        return m;
    }

    private void listarMascotas() {
        List<Mascota> lista = mascotaCtrl.listarTodas();
        if (lista.isEmpty()) { System.out.println("No hay mascotas registradas."); return; }
        System.out.println("\n--- Lista de Mascotas ---");
        lista.forEach(m -> System.out.printf("[%d] %s%n", m.getId(), m));
    }

    // ===== CITAS =====
    private void menuCitas() {
        System.out.println("\n--- Citas ---");
        System.out.println("1. Agendar cita");
        System.out.println("2. Listar todas");
        System.out.println("3. Cancelar cita");
        System.out.println("0. Volver");
        int op = leerInt("> ");
        switch (op) {
            case 1 -> agendarCita();
            case 2 -> listarCitas();
            case 3 -> cancelarCita();
        }
    }

    private void agendarCita() {
        System.out.println("\n>> Nueva Cita");
        int mascotaId  = leerInt("ID mascota: ");
        int vetId      = leerInt("ID veterinario: ");
        String fechaStr = leerString("Fecha y hora (dd/MM/yyyy HH:mm): ");
        String motivo  = leerString("Motivo: ");
        try {
            LocalDateTime fechaHora = LocalDateTime.parse(fechaStr, DT_FMT);
            Cita c = citaCtrl.agendar(mascotaId, vetId, fechaHora, motivo);
            System.out.println("✓ Cita agendada con ID: " + c.getId());
        } catch (DateTimeParseException e) {
            System.out.println("✗ Formato incorrecto. Usa: dd/MM/yyyy HH:mm");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void listarCitas() {
        List<Cita> lista = citaCtrl.listarTodas();
        if (lista.isEmpty()) { System.out.println("No hay citas registradas."); return; }
        lista.forEach(c -> System.out.printf("[%d] %s%n", c.getId(), c));
    }

    private void cancelarCita() {
        int id = leerInt("ID de la cita a cancelar: ");
        try {
            citaCtrl.cancelar(id);
            System.out.println("✓ Cita cancelada.");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    // ===== HISTORIAL =====
    private void menuHistorial() {
        System.out.println("\n--- Historial Médico ---");
        System.out.println("1. Registrar diagnóstico");
        System.out.println("2. Ver historial de una mascota");
        System.out.println("0. Volver");
        int op = leerInt("> ");
        switch (op) {
            case 1 -> registrarHistorial();
            case 2 -> verHistorial();
        }
    }

    private void registrarHistorial() {
        int citaId    = leerInt("ID de la cita: ");
        int mascotaId = leerInt("ID de la mascota: ");
        String diag   = leerString("Diagnóstico: ");
        String trat   = leerString("Tratamiento: ");
        String vacuna = leerString("Vacuna aplicada (Enter para omitir): ");
        try {
            historialCtrl.registrar(citaId, mascotaId, diag, trat, vacuna.isBlank() ? null : vacuna);
            System.out.println("✓ Historial registrado.");
        } catch (Exception e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private void verHistorial() {
        int mascotaId = leerInt("ID de la mascota: ");
        var lista = historialCtrl.historialDeMascota(mascotaId);
        if (lista.isEmpty()) { System.out.println("No hay registros para esta mascota."); return; }
        lista.forEach(h -> System.out.printf("[%s] %s | %s | Vacuna: %s%n",
            h.getFechaRegistro(), h.getDiagnostico(), h.getTratamiento(), h.getVacunaAplicada()));
    }

    // ===== HELPERS DE LECTURA =====
    private String leerString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int leerInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int val = Integer.parseInt(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un número entero.");
            }
        }
    }
}
