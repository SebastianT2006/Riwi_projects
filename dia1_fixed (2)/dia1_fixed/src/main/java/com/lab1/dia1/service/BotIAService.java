package com.lab1.dia1.service;

import com.lab1.dia1.model.Mensaje;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

@Service
public class BotIAService {

    private final ChatClient chatClient;

    @Autowired
    private MensajeService mensajeService;

    public BotIAService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public Mensaje generarRespuestaIA(String preguntaUsuario) {

    // Guardar mensaje usuario
    Mensaje mensajeUsuario = new Mensaje();
    mensajeUsuario.setRemitente("Usuario");
    mensajeUsuario.setContenido(preguntaUsuario);

    mensajeService.guardarMensaje(mensajeUsuario);

    // Obtener historial
    String historialMongo = mensajeService.obtenerHistorial()
            .stream()
            .map(m -> m.getRemitente() + ": " + m.getContenido())
            .collect(Collectors.joining("\n"));

    // Crear prompt
    String prompt = "Eres el asistente de LibroTech. Usa este historial:\n"
            + historialMongo
            + "\n\nResponde a: "
            + preguntaUsuario;

    // Generar respuesta
    String respuestaTexto = chatClient.prompt()
            .user(prompt)
            .call()
            .content();

    // Guardar respuesta bot
    Mensaje mensajeBot = new Mensaje();
    mensajeBot.setRemitente("LibroBot IA");
    mensajeBot.setContenido(respuestaTexto);

    return mensajeService.guardarMensaje(mensajeBot);
}
}