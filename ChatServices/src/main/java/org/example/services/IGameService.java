package org.example.services;

import org.example.model.GameConfiguration;
import org.example.model.GameConfigurationCell;
import org.example.model.GameMove;
import org.example.model.GameSession;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for game-related operations.
 */
public interface IGameService {

    /**
     * Start a new game for the given user.
     * @param username the username of the player
     * @return the newly created GameSession
     * @throws ChatException if user doesn't exist or game cannot start
     */
    GameSession startGame(String username) throws ChatException;

    /**
     * Validate and process a position choice made by the player.
     * @param sessionId the ID of the game session
     * @param row the row index (0-4)
     * @param col the column index (0-4)
     * @return the updated GameSession after the move
     * @throws ChatException if move is invalid or game is already finished
     */
    GameSession choosePosition(Long sessionId, int row, int col) throws ChatException;

    /**
     * Finish (end) an in-progress game session.
     * @param sessionId the ID of the game session
     * @return the finished GameSession
     * @throws ChatException if game cannot be finished
     */
    GameSession finishGame(Long sessionId) throws ChatException;

    /**
     * Get the current ranking (leaderboard) of all finished games.
     * @return list of finished GameSessions ordered by score DESC then duration ASC
     * @throws ChatException if ranking cannot be retrieved
     */
    List<GameSession> getRanking() throws ChatException;

    /**
     * Get all finished games for a specific user where they reached column 5.
     * @param username the username of the player
     * @return list of finished games where user won
     * @throws ChatException if games cannot be retrieved
     */
    List<GameSession> getFinishedGamesForUser(String username) throws ChatException;

    /**
     * Get the current (in-progress) game for a user, if any.
     * @param username the username of the player
     * @return Optional containing the in-progress game or empty
     * @throws ChatException if game cannot be retrieved
     */
    Optional<GameSession> getCurrentGame(String username) throws ChatException;

    /**
     * Get all moves for a specific game session.
     * @param sessionId the ID of the game session
     * @return list of GameMove objects ordered by play time
     * @throws ChatException if moves cannot be retrieved
     */
    List<GameMove> getGameMoves(Long sessionId) throws ChatException;

    /**
     * Get a specific game configuration.
     * @param configurationId the ID of the configuration
     * @return Optional containing the configuration or empty
     * @throws ChatException if configuration cannot be retrieved
     */
    Optional<GameConfiguration> getConfiguration(Long configurationId) throws ChatException;

    /**
     * Get all cells for a specific configuration.
     * @param configurationId the ID of the configuration
     * @return list of GameConfigurationCell objects
     * @throws ChatException if cells cannot be retrieved
     */
    List<GameConfigurationCell> getConfigurationCells(Long configurationId) throws ChatException;

    /**
     * Modify a cell's type in a configuration (used by REST service 2).
     * @param cellId the ID of the cell to modify
     * @param newCellType the new type (TRAP or FREE)
     * @return the updated GameConfigurationCell
     * @throws ChatException if cell cannot be updated
     */
    GameConfigurationCell modifyConfigurationCell(Long cellId, String newCellType) throws ChatException;
}

