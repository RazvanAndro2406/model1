package org.example.services;

import org.example.model.User;

public interface IChatServices{

    void login(User user, IChatObserver client) throws ChatException;
    void logout(User user, IChatObserver client) throws ChatException;

    // Jucătorul apasă butonul "Start Joc"
    void startGame(User user) throws ChatException;

    // Jucătorul trimite cele 2 caracteristici pentru o rundă
    void submitTraits(Long gameId, int roundNo, User user, String trait1, String trait2) throws ChatException;

}
