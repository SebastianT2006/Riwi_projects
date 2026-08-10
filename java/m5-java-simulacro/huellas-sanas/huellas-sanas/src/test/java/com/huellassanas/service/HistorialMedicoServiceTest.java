package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IHistorialMedicoDao;
import com.huellassanas.model.HistorialMedico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas Unitarias de HistorialMedicoService.
 * Valida el registro de diagnósticos y la consulta del historial por mascota.
 */
@ExtendWith(MockitoExtension.class)
class HistorialMedicoServiceTest {

    @Mock
    private IHistorialMedicoDao historialDao;

    @InjectMocks
    private HistorialMedicoService historialService;

    // ================================================================
    // TEST 1: Registrar diagnóstico válido → debe persistir
    // ================================================================
    @Test
    @DisplayName("registrar() debe persistir el historial con diagnóstico válido")
    void registrar_diagnosticoValido_debePersistir() throws SQLException {
        HistorialMedico fake = new HistorialMedico(1, 5, "Otitis leve", "Gotas óticas", null);
        fake.setId(10);
        fake.setFechaRegistro(LocalDateTime.now());
        when(historialDao.save(any())).thenReturn(fake);

        HistorialMedico resultado = historialService.registrar(1, 5, "Otitis leve", "Gotas óticas", null);

        assertNotNull(resultado);
        assertEquals(10, resultado.getId());
        assertEquals("Otitis leve", resultado.getDiagnostico());
        verify(historialDao, times(1)).save(any());
    }

    // ================================================================
    // TEST 2: Registrar con diagnóstico vacío → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("registrar() lanza excepción si el diagnóstico está vacío")
    void registrar_diagnosticoVacio_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
            historialService.registrar(1, 5, "   ", "Tratamiento", null)
        );
        verify(historialDao, never()).save(any());
    }

    // ================================================================
    // TEST 3: Registrar con diagnóstico null → IllegalArgumentException
    // ================================================================
    @Test
    @DisplayName("registrar() lanza excepción si el diagnóstico es null")
    void registrar_diagnosticoNull_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
            historialService.registrar(1, 5, null, "Tratamiento", null)
        );
    }

    // ================================================================
    // TEST 4: historialDeMascota() retorna lista ordenada por fecha
    // ================================================================
    @Test
    @DisplayName("historialDeMascota() retorna el historial completo de la mascota")
    void historialDeMascota_retornaListaCompleta() throws SQLException {
        HistorialMedico h1 = new HistorialMedico(1, 5, "Parvo tratado", "Suero IV", "Parvovirus");
        HistorialMedico h2 = new HistorialMedico(2, 5, "Control post-cirugía", "Antibiótico", null);
        when(historialDao.findByMascotaId(5)).thenReturn(List.of(h1, h2));

        List<HistorialMedico> resultado = historialService.historialDeMascota(5);

        assertEquals(2, resultado.size());
        verify(historialDao, times(1)).findByMascotaId(5);
    }

    // ================================================================
    // TEST 5: historialDeMascota() retorna lista vacía si no hay registros
    // ================================================================
    @Test
    @DisplayName("historialDeMascota() retorna lista vacía si la mascota no tiene historial")
    void historialDeMascota_sinRegistros_retornaListaVacia() throws SQLException {
        when(historialDao.findByMascotaId(99)).thenReturn(List.of());

        List<HistorialMedico> resultado = historialService.historialDeMascota(99);

        assertTrue(resultado.isEmpty());
    }
}
