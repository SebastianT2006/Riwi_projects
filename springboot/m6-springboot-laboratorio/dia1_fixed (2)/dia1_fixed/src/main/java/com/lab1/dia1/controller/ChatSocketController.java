package com.lab1.dia1.controller;

import com.lab1.dia1.model.Mensaje;
import com.lab1.dia1.service.MensajeService;
import com.lab1.dia1.service.BotIAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatSocketController {

    @Autowired
    private MensajeService mensajeService;

    @Autowired
    private BotIAService botIAService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/enviar") // Ruta: /app/enviar
    @SendTo("/tema/mensajes")  // Difunde el mensaje del usuario a todos
    public Mensaje procesarMensajeUsuario(Mensaje mensajeRecibido) {

        // 1. Guardar en MongoDB el mensaje del usuario
        Mensaje mensajeGuardado = mensajeService.guardarMensaje(mensajeRecibido);

        // 2. Generar respuesta de la IA en un hilo separado (para no bloquear)
        new Thread(() -> {
            Mensaje respuestaIA = botIAService.generarRespuestaIA(mensajeGuardado.getContenido());
            // 3. Enviar la respuesta de la IA al canal de WebSockets
            messagingTemplate.convertAndSend("/tema/mensajes", respuestaIA);
        }).start();

        return mensajeGuardado;
    }
}
