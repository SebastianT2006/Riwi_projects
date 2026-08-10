package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IUsuarioDao;
import com.huellassanas.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Servicio de Autenticación.
 * Gestiona el login, verificación de contraseñas con BCrypt
 * y el registro de nuevos usuarios con contraseña encriptada.
 *
 * La vista NUNCA llama al DAO directamente: siempre pasa por aquí.
 */
public class AuthService {

    private final IUsuarioDao usuarioDao;
    private Usuario sesionActual; // Usuario autenticado en la sesión actual

    public AuthService(IUsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    /**
     * Autentica al usuario validando email y contraseña contra BCrypt.
     * @return El usuario autenticado
     * @throws IllegalArgumentException si las credenciales son incorrectas
     */
    public Usuario login(String email, String passwordPlano) {
        try {
            Optional<Usuario> opt = usuarioDao.findByEmail(email);

            if (opt.isEmpty()) {
                throw new IllegalArgumentException("Credenciales incorrectas.");
            }

            Usuario usuario = opt.get();

            if (!usuario.isActivo()) {
                throw new IllegalArgumentException("Usuario inactivo. Contacta al administrador.");
            }

            // BCrypt.checkpw compara el texto plano contra el hash guardado en BD
            if (!BCrypt.checkpw(passwordPlano, usuario.getPassword())) {
                throw new IllegalArgumentException("Credenciales incorrectas.");
            }

            this.sesionActual = usuario;
            System.out.println("[Auth] Login exitoso: " + usuario.getNombre() + " (" + usuario.getRol() + ")");
            return usuario;

        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar credenciales: " + e.getMessage(), e);
        }
    }

    /**
     * Registra un nuevo usuario encriptando su contraseña con BCrypt.
     * @throws IllegalArgumentException si el email ya está registrado
     */
    public Usuario registrar(String nombre, String email, String passwordPlano, Usuario.Rol rol) {
        try {
            if (usuarioDao.findByEmail(email).isPresent()) {
                throw new IllegalArgumentException("El email ya está registrado: " + email);
            }

            // Generar hash BCrypt con factor de coste 12
            String hash = BCrypt.hashpw(passwordPlano, BCrypt.gensalt(12));

            Usuario nuevo = new Usuario(0, nombre, email, hash, rol, true);
            return usuarioDao.save(nuevo);

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    public void cerrarSesion() {
        this.sesionActual = null;
    }

    public Usuario getSesionActual()    { return sesionActual; }
    public boolean haySesionActiva()    { return sesionActual != null; }
}
