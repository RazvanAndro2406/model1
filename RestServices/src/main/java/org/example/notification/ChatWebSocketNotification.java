package org.example.notification;
import org.example.websocket.ChatWebsocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ChatWebSocketNotification implements ChatNotificationService {

    @Autowired
    private ChatWebsocketHandler webSocketHandler;

    public ChatWebSocketNotification() {
        System.out.println("Creating ChatWebSocketNotification");
    }

    @Override
    public void dataUpdated() {
        webSocketHandler.notifyUpdate();
    }
}