package org.example.services;

import org.example.model.GameSession;

/**
 * Observer interface for game-related events.
 * Clients implement this to receive notifications about game updates.
 */
public interface IGameObserver {
    /**
     * Called when a game is finished.
     * @param finishedGame the completed game session
     * @throws ChatException if notification processing fails
     */
    void gameFinished(GameSession finishedGame) throws ChatException;

    /**
     * Called when the leaderboard/ranking is updated.
     * @throws ChatException if notification processing fails
     */
    void rankingUpdated() throws ChatException;

    /**
     * Called when a game state changes (e.g., move made).
     * @param gameSession the updated game session
     * @throws ChatException if notification processing fails
     */
    void gameStateChanged(GameSession gameSession) throws ChatException;
}

