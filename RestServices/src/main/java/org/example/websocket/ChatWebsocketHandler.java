package org.example.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ChatWebsocketHandler extends TextWebSocketHandler {

    // Folosim o lista thread-safe pentru a gestiona sesiunile clientilor
    private static final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    public ChatWebsocketHandler() {
        System.out.println("Constructing new ChatWebsocketHandler");
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        System.out.println("[Websocket] New TextMessage received from client: " + message.getPayload());
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("New websocket session established: " + session.getId());
        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        System.out.println("Removing websocket session: " + session.getId());
        sessions.remove(session);
    }

    /**
     * Notifică toți clienții activi că o resursă s-a modificat (Adăugare/Ștergere/Update).
     */
    public void notifyUpdate() {
        System.out.println("Websockets broadcasting UPDATE signal to all connected clients.");
        TextMessage message = new TextMessage("UPDATE");

        for (WebSocketSession webSocketSession : sessions) {
            // Este recomandat sa verificam daca sesiunea e inca deschisa inainte sa scriem in ea
            if (webSocketSession.isOpen()) {
                try {
                    webSocketSession.sendMessage(message);
                } catch (IOException e) {
                    System.err.println("Error sending message to websocket session " + webSocketSession.getId() + ": " + e.getMessage());
                }
            }
        }
    }
}