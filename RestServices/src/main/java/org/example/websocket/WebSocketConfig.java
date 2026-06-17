package org.example.websocket; // Sau pachetul pe care îl folosești

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    // Injectăm handler-ul tău pe care deja l-ai făcut @Component
    //Spring va creea auomat obiectul chatWebsocketHandler și îl va injecta aici
    @Autowired
    private ChatWebsocketHandler chatWebsocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Aici mapăm adresa URL pe care o va apela clientul React
        registry.addHandler(chatWebsocketHandler, "/spectacles").setAllowedOrigins("*");
        System.out.println("Endpoint-ul WebSocket a fost deschis pe adresa: /spectacles");
    }
}