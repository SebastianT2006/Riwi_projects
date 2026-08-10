package com.huellassanas.view.swing;

import com.huellassanas.controller.*;
import com.huellassanas.model.Usuario;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana de Login (Swing).
 *
 * REGLA MVC: solo habla con AuthController.
 * El mismo controlador usado por ConsoleView evidencia el desacoplamiento.
 */
public class LoginFrame extends JFrame {

    private final AuthController          authCtrl;
    private final ClienteController       clienteCtrl;
    private final MascotaController       mascotaCtrl;
    private final CitaController          citaCtrl;
    private final HistorialMedicoController historialCtrl;

    private JTextField     txtEmail;
    private JPasswordField txtPassword;
    private JButton        btnLogin;
    private JLabel         lblMensaje;

    public LoginFrame(AuthController authCtrl, ClienteController clienteCtrl,
                      MascotaController mascotaCtrl, CitaController citaCtrl,
                      HistorialMedicoController historialCtrl) {
        this.authCtrl      = authCtrl;
        this.clienteCtrl   = clienteCtrl;
        this.mascotaCtrl   = mascotaCtrl;
        this.citaCtrl      = citaCtrl;
        this.historialCtrl = historialCtrl;
        initUI();
    }

    private void initUI() {
        setTitle("Huellas Sanas - Iniciar Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        // Título
        JLabel titulo = new JLabel("🐾 Huellas Sanas", JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        // Email
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField(20);
        gbc.gridx = 1;
        panel.add(txtEmail, gbc);

        // Contraseña
        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Contraseña:"), gbc);
        txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        // Botón login
        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBackground(new Color(46, 139, 87));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        // Mensaje de error
        lblMensaje = new JLabel("", JLabel.CENTER);
        lblMensaje.setForeground(Color.RED);
        gbc.gridy = 4;
        panel.add(lblMensaje, gbc);

        // Acción del botón
        btnLogin.addActionListener(e -> handleLogin());
        // También permite Enter en el campo contraseña
        txtPassword.addActionListener(e -> handleLogin());

        add(panel);
        setVisible(true);
    }

    private void handleLogin() {
        String email = txtEmail.getText().trim();
        String pass  = new String(txtPassword.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Completa todos los campos.");
            return;
        }

        try {
            Usuario usuario = authCtrl.login(email, pass);
            lblMensaje.setForeground(new Color(0, 128, 0));
            lblMensaje.setText("Bienvenido/a, " + usuario.getNombre());

            // Abrir ventana principal y cerrar login
            SwingUtilities.invokeLater(() -> {
                dispose();
                new MainFrame(authCtrl, clienteCtrl, mascotaCtrl, citaCtrl, historialCtrl, usuario);
            });

        } catch (Exception ex) {
            lblMensaje.setForeground(Color.RED);
            lblMensaje.setText(ex.getMessage());
            txtPassword.setText("");
        }
    }
}
