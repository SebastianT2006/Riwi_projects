package com.huellassanas.service;

import com.huellassanas.dao.interfaces.ICitaDao;
import com.huellassanas.model.Cita;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas Unitarias de CitaService.
 * Valida la regla de negocio más crítica del sistema:
 * la imposibilidad de superponer citas médicas.
 *
 * Usa Mockito para simular el DAO sin necesitar una BD real.
 */
@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private ICitaDao citaDao;

    @InjectMocks
    private CitaService citaService;

    private LocalDateTime fechaHoraValida;
    private LocalDateTime fechaHoraConflicto;

    @BeforeEach
    void setUp() {
        // Fecha futura para pruebas de cita válida
        fechaHoraValida    = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        fechaHoraConflicto = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
    }

    // ================================================================
    // TEST 1: Agendar cita sin conflicto → debe persistir correctamente
    // ================================================================
    @Test
    @DisplayName("Debe agendar una cita cuando no hay conflicto de horario")
    void agendarCita_sinConflicto_debePersistir() throws SQLException {
        // GIVEN: el DAO dice que no hay conflicto
        when(citaDao.existeConflictoHorario(1, fechaHoraValida)).thenReturn(false);

        Cita citaGuardada = new Cita(99, 1, 1, fechaHoraValida, "Consulta", Cita.Estado.PENDIENTE);
        when(citaDao.save(any(Cita.class))).thenReturn(citaGuardada);

        // WHEN: se intenta agendar
        Cita resultado = citaService.agendarCita(1, 1, fechaHoraValida, "Consulta");

        // THEN: la cita fue persistida con el ID asignado
        assertNotNull(resultado);
        assertEquals(99, resultado.getId());
        assertEquals(Cita.Estado.PENDIENTE, resultado.getEstado());

        // Verificar que el DAO save fue llamado exactamente una vez
        verify(citaDao, times(1)).save(any(Cita.class));
    }

    // ================================================================
    // TEST 2: Agendar con conflicto → debe lanzar IllegalStateException
    // ================================================================
    @Test
    @DisplayName("Debe lanzar IllegalStateException cuando hay conflicto de horario")
    void agendarCita_conConflicto_debeLanzarExcepcion() throws SQLException {
        // GIVEN: el DAO detecta un conflicto
        when(citaDao.existeConflictoHorario(1, fechaHoraConflicto)).thenReturn(true);

        // WHEN + THEN: se lanza la excepción con el mensaje correcto
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
            citaService.agendarCita(2, 1, fechaHoraConflicto, "Vacunación")
        );

        assertTrue(ex.getMessage().contains("Conflicto de horario"),
            "El mensaje debe indicar el conflicto de horario");

        // Verificar que el DAO save NUNCA fue llamado (no se persistió nada)
        verify(citaDao, never()).save(any(Cita.class));
    }

    // ================================================================
    // TEST 3: Agendar en el pasado → debe lanzar IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("Debe lanzar IllegalArgumentException si la fecha es en el pasado")
    void agendarCita_enElPasado_debeLanzarExcepcion() throws SQLException {
        LocalDateTime fechaPasado = LocalDateTime.now().minusDays(1);

        // Cuando se revisa conflicto con la fecha pasada, no hay conflicto
        when(citaDao.existeConflictoHorario(anyInt(), eq(fechaPasado))).thenReturn(false);

        // WHEN + THEN
        assertThrows(IllegalArgumentException.class, () ->
            citaService.agendarCita(1, 1, fechaPasado, "Cita pasada")
        );

        verify(citaDao, never()).save(any(Cita.class));
    }

    // ================================================================
    // TEST 4: Cancelar una cita PENDIENTE → debe cambiar estado
    // ================================================================
    @Test
    @DisplayName("Debe cancelar una cita en estado PENDIENTE")
    void cancelarCita_pendiente_debeCambiarEstado() throws SQLException {
        Cita citaPendiente = new Cita(5, 1, 1, fechaHoraValida, "Revisión", Cita.Estado.PENDIENTE);
        when(citaDao.findById(5)).thenReturn(Optional.of(citaPendiente));
        when(citaDao.update(any())).thenReturn(true);

        // WHEN
        citaService.cancelarCita(5);

        // THEN: el estado fue cambiado a CANCELADA
        assertEquals(Cita.Estado.CANCELADA, citaPendiente.getEstado());
        verify(citaDao, times(1)).update(citaPendiente);
    }

    // ================================================================
    // TEST 5: Cancelar una cita COMPLETADA → debe lanzar excepción
    // ================================================================
    @Test
    @DisplayName("No debe permitir cancelar una cita ya completada")
    void cancelarCita_completada_debeLanzarExcepcion() throws SQLException {
        Cita citaCompletada = new Cita(7, 1, 1, fechaHoraValida, "Cirugía", Cita.Estado.COMPLETADA);
        when(citaDao.findById(7)).thenReturn(Optional.of(citaCompletada));

        assertThrows(IllegalStateException.class, () ->
            citaService.cancelarCita(7)
        );

        // Verificar que no se actualizó nada en BD
        verify(citaDao, never()).update(any());
    }

    // ================================================================
    // TEST 6: Listar citas → retorna lo que el DAO provee
    // ================================================================
    @Test
    @DisplayName("Debe retornar la lista de citas del DAO")
    void listarTodas_debeRetornarLista() throws SQLException {
        List<Cita> citasFake = List.of(
            new Cita(1, 1, 1, fechaHoraValida, "Consulta", Cita.Estado.PENDIENTE),
            new Cita(2, 2, 1, fechaHoraValida.plusHours(1), "Vacuna", Cita.Estado.COMPLETADA)
        );
        when(citaDao.findAll()).thenReturn(citasFake);

        List<Cita> resultado = citaService.listarTodas();

        assertEquals(2, resultado.size());
        verify(citaDao, times(1)).findAll();
    }
}
