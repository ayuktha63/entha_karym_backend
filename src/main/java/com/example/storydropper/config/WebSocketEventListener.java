package com.example.storydropper.config;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class WebSocketEventListener {

    private final SimpMessageSendingOperations messagingTemplate;
    // We start with 0; the number tracks active websocket sessions
    private final AtomicInteger activeUsers = new AtomicInteger(0);

    public WebSocketEventListener(SimpMessageSendingOperations messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        int count = activeUsers.incrementAndGet();
        messagingTemplate.convertAndSend("/topic/active-users", count);
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        int count = activeUsers.decrementAndGet();
        if (count < 0) {
            activeUsers.set(0);
            count = 0;
        }
        messagingTemplate.convertAndSend("/topic/active-users", count);
    }
}
