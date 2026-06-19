package org.example.services;

import org.example.model.GameSession;
import org.example.model.LeaderboardEntry;
import org.example.model.MoveResult;
import org.example.model.User;

import java.util.List;

public interface IChatServices{

    void login(User user, IChatObserver client) throws ChatException;
    void logout(User user, IChatObserver client) throws ChatException;

    // 1. Începere joc
    GameSession startGame(User user) throws ChatException;

    // 2. Alegere poziție (trimitem sesiunea curentă, linia și coloana aleasă)
    MoveResult choosePosition(User user, Long sessionId, int row, int col) throws ChatException;

    // 3. Preluare clasament inițial (la login/începere)
    List<LeaderboardEntry> getLeaderboard() throws ChatException;
}
