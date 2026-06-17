package org.example.services;

import org.example.model.User;

import java.util.List;
import java.util.Optional;

public interface INetworkProtocol {

    // Metodele de autentificare
    void login(User user, IChatObserver client) throws ChatException;
    void logout(User user, IChatObserver client) throws ChatException;

    // Metodele de joc
    void startGame(User user) throws ChatException;
    void submitTraits(Long gameId, int roundNo, User user, String trait1, String trait2) throws ChatException;
}
