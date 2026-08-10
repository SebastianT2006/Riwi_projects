package com.huellassanas.view.swing;

import com.huellassanas.controller.*;
import com.huellassanas.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Ventana Principal del sistema (Swing).
 *
 * REGLA MVC: solo se comunica con Controladores.
 * Usa el MISMO núcleo de negocio que la ConsoleView:
 * CitaController, MascotaController, etc. — sin tocar DAOs ni Services.
 */
public class MainFrame extends JFrame {

    private final AuthController           authCtrl;
    private final ClienteController        clienteCtrl;
    private final MascotaController        mascotaCtrl;
    private final CitaController           citaCtrl;
    private final HistorialMedicoController historialCtrl;
    private final Usuario                  usuarioActual;

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public MainFrame(AuthController authCtrl, ClienteController clienteCtrl,
                     MascotaController mascotaCtrl, CitaController citaCtrl,
                     HistorialMedicoController historialCtrl, Usuario usuarioActual) {
        this.authCtrl      = authCtrl;
        this.clienteCtrl   = clienteCtrl;
        this.mascotaCtrl   = mascotaCtrl;
        this.citaCtrl      = citaCtrl;
        this.historialCtrl = historialCtrl;
        this.usuarioActual = usuarioActual;
        initUI();
    }

    private void initUI() {
        setTitle("Huellas Sanas — " + usuarioActual.getNombre() + " [" + usuarioActual.getRol() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("🏠 Inicio",        buildInicioPanel());
        tabs.addTab("👥 Clientes",       buildClientesPanel());
        tabs.addTab("🐾 Mascotas",       buildMascotasPanel());
        tabs.addTab("📅 Citas",          buildCitasPanel());
        tabs.addTab("📋 Historial",      buildHistorialPanel());

        add(tabs);

        // Botón cerrar sesión en la barra
        JButton btnLogout = new JButton("Cerrar sesión");
        btnLogout.addActionListener(e -> {
            authCtrl.cerrarSesion();
            dispose();
            new LoginFrame(authCtrl, clienteCtrl, mascotaCtrl, citaCtrl, historialCtrl);
        });
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.add(new JLabel("Usuario: " + usuarioActual.getNombre() + "  |  "));
        topBar.add(btnLogout);
        add(topBar, BorderLayout.NORTH);

        setVisible(true);
    }

    // ===== PANEL INICIO =====
    private JPanel buildInicioPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel lbl = new JLabel(
            "<html><center><br><h1>🐾 Clínica Huellas Sanas</h1>" +
            "<p>Sistema de Gestión Interno v1.0</p>" +
            "<p>Usa las pestañas para navegar.</p></center></html>",
            JLabel.CENTER
        );
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    // ===== PANEL CLIENTES =====
    private JPanel buildClientesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Nombre", "Apellido", "Teléfono", "Email"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        cargarClientes(model);

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        JTextField fNombre    = new JTextField();
        JTextField fApellido  = new JTextField();
        JTextField fTelefono  = new JTextField();
        JTextField fEmail     = new JTextField();
        JTextField fDireccion = new JTextField();
        form.add(new JLabel("Nombre:")); form.add(fNombre);
        form.add(new JLabel("Apellido:")); form.add(fApellido);
        form.add(new JLabel("Teléfono:")); form.add(fTelefono);
        form.add(new JLabel("Email:")); form.add(fEmail);
        form.add(new JLabel("Dirección:")); form.add(fDireccion);

        JButton btnGuardar = new JButton("Registrar Cliente");
        JButton btnRefresh = new JButton("↻ Actualizar lista");
        form.add(btnGuardar); form.add(btnRefresh);

        btnGuardar.addActionListener(e -> {
            try {
                Cliente c = new Cliente(0, fNombre.getText(), fApellido.getText(),
                    fTelefono.getText(), fEmail.getText(), fDireccion.getText());
                clienteCtrl.guardar(c);
                JOptionPane.showMessageDialog(this, "✓ Cliente registrado.");
                cargarClientes(model);
                fNombre.setText(""); fApellido.setText(""); fTelefono.setText("");
                fEmail.setText(""); fDireccion.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRefresh.addActionListener(e -> cargarClientes(model));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarClientes(DefaultTableModel model) {
        model.setRowCount(0);
        clienteCtrl.listarTodos().forEach(c ->
            model.addRow(new Object[]{c.getId(), c.getNombre(), c.getApellido(), c.getTelefono(), c.getEmail()})
        );
    }

    // ===== PANEL MASCOTAS =====
    private JPanel buildMascotasPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Nombre", "Especie", "Raza", "Dueño"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        cargarMascotas(model);

        // Formulario Registro Integral
        JPanel form = new JPanel(new GridLayout(7, 2, 5, 5));
        JTextField fClienteId  = new JTextField();
        JTextField fNombre     = new JTextField();
        JTextField fEspecie    = new JTextField();
        JTextField fRaza       = new JTextField();
        JTextField fVetId      = new JTextField();
        JTextField fFechaHora  = new JTextField("dd/MM/yyyy HH:mm");
        JTextField fMotivo     = new JTextField();

        form.add(new JLabel("ID Cliente (dueño):")); form.add(fClienteId);
        form.add(new JLabel("Nombre mascota:"));     form.add(fNombre);
        form.add(new JLabel("Especie:"));            form.add(fEspecie);
        form.add(new JLabel("Raza:"));               form.add(fRaza);
        form.add(new JLabel("ID Veterinario:"));     form.add(fVetId);
        form.add(new JLabel("Fecha/hora cita:"));    form.add(fFechaHora);
        form.add(new JLabel("Motivo cita:"));        form.add(fMotivo);

        JPanel botones = new JPanel(new FlowLayout());
        JButton btnIntegral = new JButton("Registro Integral (mascota + cita)");
        JButton btnRefresh  = new JButton("↻ Actualizar");
        botones.add(btnIntegral);
        botones.add(btnRefresh);

        btnIntegral.addActionListener(e -> {
            try {
                Mascota m = new Mascota();
                m.setClienteId(Integer.parseInt(fClienteId.getText().trim()));
                m.setNombre(fNombre.getText().trim());
                m.setEspecie(fEspecie.getText().trim());
                m.setRaza(fRaza.getText().trim());
                int vetId = Integer.parseInt(fVetId.getText().trim());
                LocalDateTime dt = LocalDateTime.parse(fFechaHora.getText().trim(), DT_FMT);
                mascotaCtrl.registroIntegral(m, vetId, dt, fMotivo.getText().trim());
                JOptionPane.showMessageDialog(this, "✓ Registro Integral exitoso.");
                cargarMascotas(model);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Formato de fecha: dd/MM/yyyy HH:mm", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRefresh.addActionListener(e -> cargarMascotas(model));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(form, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarMascotas(DefaultTableModel model) {
        model.setRowCount(0);
        mascotaCtrl.listarTodas().forEach(m ->
            model.addRow(new Object[]{m.getId(), m.getNombre(), m.getEspecie(), m.getRaza(), m.getNombreCliente()})
        );
    }

    // ===== PANEL CITAS =====
    private JPanel buildCitasPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Mascota", "Veterinario", "Fecha/Hora", "Motivo", "Estado"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        cargarCitas(model);

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField fMascotaId = new JTextField();
        JTextField fVetId     = new JTextField();
        JTextField fFecha     = new JTextField("dd/MM/yyyy HH:mm");
        JTextField fMotivo    = new JTextField();
        JTextField fCancelar  = new JTextField();

        form.add(new JLabel("ID Mascota:"));        form.add(fMascotaId);
        form.add(new JLabel("ID Veterinario:"));    form.add(fVetId);
        form.add(new JLabel("Fecha/hora:"));        form.add(fFecha);
        form.add(new JLabel("Motivo:"));            form.add(fMotivo);
        form.add(new JLabel("ID Cita a cancelar:")); form.add(fCancelar);

        JPanel botones = new JPanel(new FlowLayout());
        JButton btnAgendar  = new JButton("Agendar Cita");
        JButton btnCancelar = new JButton("Cancelar Cita");
        JButton btnRefresh  = new JButton("↻ Actualizar");
        botones.add(btnAgendar); botones.add(btnCancelar); botones.add(btnRefresh);

        btnAgendar.addActionListener(e -> {
            try {
                int mascotaId = Integer.parseInt(fMascotaId.getText().trim());
                int vetId     = Integer.parseInt(fVetId.getText().trim());
                LocalDateTime dt = LocalDateTime.parse(fFecha.getText().trim(), DT_FMT);
                citaCtrl.agendar(mascotaId, vetId, dt, fMotivo.getText().trim());
                JOptionPane.showMessageDialog(this, "✓ Cita agendada correctamente.");
                cargarCitas(model);
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Conflicto de Horario", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> {
            try {
                citaCtrl.cancelar(Integer.parseInt(fCancelar.getText().trim()));
                JOptionPane.showMessageDialog(this, "✓ Cita cancelada.");
                cargarCitas(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRefresh.addActionListener(e -> cargarCitas(model));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(form, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarCitas(DefaultTableModel model) {
        model.setRowCount(0);
        citaCtrl.listarTodas().forEach(c ->
            model.addRow(new Object[]{c.getId(), c.getNombreMascota(), c.getNombreVeterinario(),
                c.getFechaHora(), c.getMotivo(), c.getEstado()})
        );
    }

    // ===== PANEL HISTORIAL =====
    private JPanel buildHistorialPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Mascota", "Diagnóstico", "Tratamiento", "Vacuna", "Fecha"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JPanel busq = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField fMascotaId = new JTextField(6);
        JButton btnBuscar = new JButton("Ver historial de mascota");
        busq.add(new JLabel("ID Mascota:")); busq.add(fMascotaId); busq.add(btnBuscar);

        btnBuscar.addActionListener(e -> {
            try {
                int id = Integer.parseInt(fMascotaId.getText().trim());
                model.setRowCount(0);
                historialCtrl.historialDeMascota(id).forEach(h ->
                    model.addRow(new Object[]{h.getId(), h.getNombreMascota(), h.getDiagnostico(),
                        h.getTratamiento(), h.getVacunaAplicada(), h.getFechaRegistro()})
                );
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa un ID válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Formulario registro historial
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField fCitaId = new JTextField(); JTextField fMasc = new JTextField();
        JTextField fDiag   = new JTextField(); JTextField fTrat  = new JTextField();
        JTextField fVacuna = new JTextField();
        form.add(new JLabel("ID Cita:"));     form.add(fCitaId);
        form.add(new JLabel("ID Mascota:"));  form.add(fMasc);
        form.add(new JLabel("Diagnóstico:")); form.add(fDiag);
        form.add(new JLabel("Tratamiento:")); form.add(fTrat);
        form.add(new JLabel("Vacuna:"));      form.add(fVacuna);
        JButton btnRegistrar = new JButton("Registrar Diagnóstico");
        btnRegistrar.addActionListener(e -> {
            try {
                historialCtrl.registrar(
                    Integer.parseInt(fCitaId.getText().trim()),
                    Integer.parseInt(fMasc.getText().trim()),
                    fDiag.getText().trim(), fTrat.getText().trim(),
                    fVacuna.getText().isBlank() ? null : fVacuna.getText().trim()
                );
                JOptionPane.showMessageDialog(this, "✓ Diagnóstico registrado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(form, BorderLayout.CENTER);
        sur.add(btnRegistrar, BorderLayout.SOUTH);

        panel.add(busq, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }
}
