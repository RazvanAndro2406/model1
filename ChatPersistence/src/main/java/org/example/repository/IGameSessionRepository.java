package org.example.repository;

import org.example.model.GameSession;

import java.util.List;

/**
 * Repository interface for GameSession entities.
 */
public interface IGameSessionRepository extends RepositoryWithOptional<Long, GameSession> {
    /**
     * Find all completed game sessions for a given user, ordered by score descending then by duration.
     * @param username the username of the player
     * @return list of completed game sessions
     */
    List<GameSession> findCompletedGamesByUsername(String username);

    /**
     * Find the current (in-progress) game session for a user.
     * @param username the username of the player
     * @return the in-progress game session if exists, null otherwise
     */
    GameSession findCurrentGameByUsername(String username);

    /**
     * Get the current leaderboard (top finished games ordered by score desc then duration asc).
     * @return list of finished game sessions for leaderboard display
     */
    List<GameSession> getLeaderboard();
}

