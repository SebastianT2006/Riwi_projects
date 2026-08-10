package com.lab1.dia1.service;

import com.lab1.dia1.model.Mensaje;
import com.lab1.dia1.repository.MensajeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MensajeService {

    private final MensajeRepository mensajeRepository;

    public MensajeService(MensajeRepository mensajeRepository) {
        this.mensajeRepository = mensajeRepository;
    }

    // Guardar mensaje
    public Mensaje guardarMensaje(Mensaje mensaje) {
        return mensajeRepository.save(mensaje);
    }

    // Obtener historial completo
    public List<Mensaje> obtenerHistorial() {
        return mensajeRepository.findAll();
    }
}