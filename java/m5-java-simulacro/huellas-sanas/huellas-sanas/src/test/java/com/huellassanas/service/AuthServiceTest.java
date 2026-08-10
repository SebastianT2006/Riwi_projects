package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IUsuarioDao;
import com.huellassanas.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas Unitarias de AuthService.
 * Valida login, contraseñas incorrectas, usuarios inactivos
 * y que las contraseñas NUNCA se guarden en texto plano.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private IUsuarioDao usuarioDao;

    @InjectMocks
    private AuthService authService;

    private Usuario usuarioActivo;
    private final String PASSWORD_PLANO = "Admin123!";
    private String hashBcrypt;

    @BeforeEach
    void setUp() {
        // Generar hash real de BCrypt para las pruebas
        hashBcrypt = BCrypt.hashpw(PASSWORD_PLANO, BCrypt.gensalt(12));
        usuarioActivo = new Usuario(1, "Admin", "admin@test.com", hashBcrypt, Usuario.Rol.ADMIN, true);
    }

    // ================================================================
    // TEST 1: Login exitoso con credenciales correctas
    // ================================================================
    @Test
    @DisplayName("Login exitoso con email y contraseña correctos")
    void login_credencialesCorrectas_retornaUsuario() throws SQLException {
        when(usuarioDao.findByEmail("admin@test.com")).thenReturn(Optional.of(usuarioActivo));

        Usuario resultado = authService.login("admin@test.com", PASSWORD_PLANO);

        assertNotNull(resultado);
        assertEquals("admin@test.com", resultado.getEmail());
        assertEquals(Usuario.Rol.ADMIN, resultado.getRolEnum());
        assertTrue(authService.haySesionActiva());
    }

    // ================================================================
    // TEST 2: Login con contraseña incorrecta → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("Login falla con contraseña incorrecta")
    void login_passwordIncorrecta_lanzaExcepcion() throws SQLException {
        when(usuarioDao.findByEmail("admin@test.com")).thenReturn(Optional.of(usuarioActivo));

        assertThrows(IllegalArgumentException.class, () ->
            authService.login("admin@test.com", "contraseñaMal")
        );

        assertFalse(authService.haySesionActiva());
    }

    // ================================================================
    // TEST 3: Login con email inexistente → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("Login falla si el email no existe en la BD")
    void login_emailNoExiste_lanzaExcepcion() throws SQLException {
        when(usuarioDao.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
            authService.login("noexiste@test.com", PASSWORD_PLANO)
        );
    }

    // ================================================================
    // TEST 4: Login con usuario inactivo → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("Login falla si el usuario está inactivo")
    void login_usuarioInactivo_lanzaExcepcion() throws SQLException {
        Usuario inactivo = new Usuario(2, "Bloqueado", "bloqueado@test.com", hashBcrypt, Usuario.Rol.RECEPCIONISTA, false);
        when(usuarioDao.findByEmail("bloqueado@test.com")).thenReturn(Optional.of(inactivo));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            authService.login("bloqueado@test.com", PASSWORD_PLANO)
        );

        assertTrue(ex.getMessage().contains("inactivo"));
    }

    // ================================================================
    // TEST 5: La contraseña registrada NUNCA es texto plano
    // ================================================================
    @Test
    @DisplayName("Al registrar usuario, la contraseña se guarda como hash BCrypt (nunca texto plano)")
    void registrar_passwordSiempreHasheada() throws SQLException {
        when(usuarioDao.findByEmail(anyString())).thenReturn(Optional.empty());
        when(usuarioDao.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.registrar("Nuevo", "nuevo@test.com", PASSWORD_PLANO, Usuario.Rol.RECEPCIONISTA);

        // Capturar el usuario que se envió al DAO para verificar el hash
        verify(usuarioDao).save(argThat(u -> {
            // La contraseña guardada NO debe ser el texto plano
            assertNotEquals(PASSWORD_PLANO, u.getPassword(),
                "La contraseña NO debe guardarse en texto plano");
            // Debe ser un hash BCrypt válido
            assertTrue(BCrypt.checkpw(PASSWORD_PLANO, u.getPassword()),
                "La contraseña debe ser un hash BCrypt verificable");
            return true;
        }));
    }

    // ================================================================
    // TEST 6: Registrar con email duplicado → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("Registrar falla si el email ya está en uso")
    void registrar_emailDuplicado_lanzaExcepcion() throws SQLException {
        when(usuarioDao.findByEmail("admin@test.com")).thenReturn(Optional.of(usuarioActivo));

        assertThrows(IllegalArgumentException.class, () ->
            authService.registrar("Otro Admin", "admin@test.com", PASSWORD_PLANO, Usuario.Rol.ADMIN)
        );

        // Verificar que nunca se intentó insertar en BD
        verify(usuarioDao, never()).save(any());
    }

    // ================================================================
    // TEST 7: Cerrar sesión limpia el estado
    // ================================================================
    @Test
    @DisplayName("Cerrar sesión elimina el usuario activo")
    void cerrarSesion_limpiaEstado() throws SQLException {
        when(usuarioDao.findByEmail("admin@test.com")).thenReturn(Optional.of(usuarioActivo));
        authService.login("admin@test.com", PASSWORD_PLANO);
        assertTrue(authService.haySesionActiva());

        authService.cerrarSesion();

        assertFalse(authService.haySesionActiva());
        assertNull(authService.getSesionActual());
    }
}
