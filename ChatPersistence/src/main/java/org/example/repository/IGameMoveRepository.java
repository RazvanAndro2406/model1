package org.example.repository;

import org.example.model.GameMove;

import java.util.List;

/**
 * Repository interface for GameMove entities.
 */
public interface IGameMoveRepository extends RepositoryWithOptional<Long, GameMove> {
    /**
     * Find all moves for a specific game session.
     * @param sessionId the ID of the game session
     * @return list of moves ordered by play time
     */
    List<GameMove> findMovesBySessionId(Long sessionId);
}

