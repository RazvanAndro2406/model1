package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.*;
import org.example.repository.*;
import org.example.services.ChatException;
import org.example.services.IGameObserver;
import org.example.services.IGameService;
import org.example.services.IChatServices;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementation of IGameService with all game logic.
 * Handles game sessions, board generation, move validation, ranking, etc.
 */
public class GameServiceImpl implements IGameService {
    private static final Logger logger = LogManager.getLogger(GameServiceImpl.class);

    private final IGameConfigurationRepository configRepo;
    private final IGameConfigurationCellRepository cellRepo;
    private final IGameSessionRepository sessionRepo;
    private final IGameMoveRepository moveRepo;
    private final IUserRepository userRepo;
    private final IChatServices chatServices;

    // Observer pattern for game events
    private final List<IGameObserver> observers = new CopyOnWriteArrayList<>();

    private static final int BOARD_ROWS = 5;
    private static final int BOARD_COLS = 5;
    private static final int TOTAL_TRAPS = 6;
    private static final int POINTS_MULTIPLIER = 2;

    public GameServiceImpl(IGameConfigurationRepository configRepo,
                         IGameConfigurationCellRepository cellRepo,
                         IGameSessionRepository sessionRepo,
                         IGameMoveRepository moveRepo,
                         IUserRepository userRepo,
                         IChatServices chatServices) {
        this.configRepo = configRepo;
        this.cellRepo = cellRepo;
        this.sessionRepo = sessionRepo;
        this.moveRepo = moveRepo;
        this.userRepo = userRepo;
        this.chatServices = chatServices;
        logger.info("GameServiceImpl initialized");
    }

    // Alternative constructor without IChatServices (for now)
    public GameServiceImpl(IGameConfigurationRepository configRepo,
                         IGameConfigurationCellRepository cellRepo,
                         IGameSessionRepository sessionRepo,
                         IGameMoveRepository moveRepo,
                         IUserRepository userRepo) {
        this(configRepo, cellRepo, sessionRepo, moveRepo, userRepo, null);
    }

    // ==================== Observer Management ====================

    public void addGameObserver(IGameObserver observer) {
        observers.add(observer);
        logger.debug("Added game observer: {}", observer.getClass().getSimpleName());
    }

    public void removeGameObserver(IGameObserver observer) {
        observers.remove(observer);
        logger.debug("Removed game observer: {}", observer.getClass().getSimpleName());
    }

    private void notifyGameFinished(GameSession finishedGame) throws ChatException {
        for (IGameObserver observer : observers) {
            try {
                observer.gameFinished(finishedGame);
            } catch (Exception e) {
                logger.error("Error notifying observer on game finished: {}", e.getMessage(), e);
            }
        }
    }

    private void notifyRankingUpdated() throws ChatException {
        for (IGameObserver observer : observers) {
            try {
                observer.rankingUpdated();
            } catch (Exception e) {
                logger.error("Error notifying observer on ranking updated: {}", e.getMessage(), e);
            }
        }
    }

    private void notifyGameStateChanged(GameSession gameSession) throws ChatException {
        for (IGameObserver observer : observers) {
            try {
                observer.gameStateChanged(gameSession);
            } catch (Exception e) {
                logger.error("Error notifying observer on game state changed: {}", e.getMessage(), e);
            }
        }
    }

    // ==================== Core Game Operations ====================

    @Override
    public GameSession startGame(String username) throws ChatException {
        logger.info("Starting new game for user: {}", username);

        // TODO: Validate user exists
        // User user = validateUserExists(username);

        try {
            // TODO: Select or generate game configuration
            // For now, let's assume config ID 1 exists (created by init script)
            Optional<GameConfiguration> configOpt = configRepo.findOne(1L);
            if (configOpt.isEmpty()) {
                logger.error("No game configuration available");
                throw new ChatException("No game configuration available");
            }
            GameConfiguration config = configOpt.get();

            // Create new game session
            GameSession session = new GameSession(username, config, LocalDateTime.now());
            Optional<GameSession> savedOpt = sessionRepo.save(session);

            if (savedOpt.isEmpty()) {
                throw new ChatException("Failed to save game session");
            }

            GameSession savedSession = savedOpt.get();
            logger.info("Game session started with id: {}", savedSession.getId());

            notifyGameStateChanged(savedSession);
            return savedSession;

        } catch (Exception e) {
            logger.error("Error starting game for user {}: {}", username, e.getMessage(), e);
            throw new ChatException("Error starting game: " + e.getMessage());
        }
    }

    @Override
    public GameSession choosePosition(Long sessionId, int row, int col) throws ChatException {
        logger.info("User choosing position: session={}, row={}, col={}", sessionId, row, col);

        try {
            // TODO: Validate inputs
            if (row < 0 || row >= BOARD_ROWS || col < 0 || col >= BOARD_COLS) {
                throw new ChatException("Invalid position: row=" + row + ", col=" + col);
            }

            // Load game session
            Optional<GameSession> sessionOpt = sessionRepo.findOne(sessionId);
            if (sessionOpt.isEmpty()) {
                throw new ChatException("Game session not found");
            }

            GameSession session = sessionOpt.get();

            // Validate game is in progress
            if (!session.getStatus().equals(GameStatus.IN_PROGRESS)) {
                throw new ChatException("Game is already finished: " + session.getStatus());
            }

            // TODO: Validate column matches current column
            // if (col != session.getCurrentColumn() - 1) {
            //     throw new ChatException("Expected column " + session.getCurrentColumn() + ", got " + (col+1));
            // }

            // Load configuration and cell
            GameConfiguration config = session.getConfiguration();
            List<GameConfigurationCell> cells = getConfigurationCells(config.getId());

            // Find the chosen cell
            GameConfigurationCell chosenCell = cells.stream()
                    .filter(c -> c.getRow() == row && c.getCol() == col)
                    .findFirst()
                    .orElseThrow(() -> new ChatException("Cell not found at position row=" + row + ", col=" + col));

            // Check if it's a trap
            boolean isTrap = chosenCell.getCellType().equals(CellType.TRAP);
            int columnIndex = col + 1; // 1-based for points calculation
            int pointsAwarded = isTrap ? 0 : (POINTS_MULTIPLIER * columnIndex);

            // Create and save the move
            GameMove move = new GameMove(session, row, col, columnIndex, isTrap, pointsAwarded, LocalDateTime.now());
            moveRepo.save(move);

            if (isTrap) {
                // Game lost
                session.setStatus(GameStatus.LOST);
                session.setEndTime(LocalDateTime.now());
                calculateAndSetDuration(session);
                logger.info("Game {} lost - hit trap at ({},{})", sessionId, row, col);
            } else {
                // Valid move
                session.setScore(session.getScore() + pointsAwarded);
                session.setCurrentColumn(columnIndex + 1);

                if (columnIndex == BOARD_COLS) {
                    // Reached last column - won
                    session.setStatus(GameStatus.WON);
                    session.setEndTime(LocalDateTime.now());
                    calculateAndSetDuration(session);
                    logger.info("Game {} won - reached column 5", sessionId);
                } else {
                    logger.info("Game {} valid move at ({},{}), score={}, next column={}", 
                            sessionId, row, col, session.getScore(), session.getCurrentColumn());
                }
            }

            // Save updated session
            Optional<GameSession> updatedOpt = sessionRepo.update(session);
            if (updatedOpt.isEmpty()) {
                throw new ChatException("Failed to update game session");
            }

            GameSession updated = updatedOpt.get();

            // If game finished, notify observers
            if (!updated.getStatus().equals(GameStatus.IN_PROGRESS)) {
                notifyGameFinished(updated);
                if (chatServices != null) {
                    try {
                        chatServices.domainDataChanged("ranking");
                    } catch (Exception e) {
                        logger.warn("Error notifying clients of ranking change: {}", e.getMessage());
                    }
                }
            } else {
                notifyGameStateChanged(updated);
            }

            return updated;

        } catch (ChatException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error choosing position: {}", e.getMessage(), e);
            throw new ChatException("Error processing move: " + e.getMessage());
        }
    }

    @Override
    public GameSession finishGame(Long sessionId) throws ChatException {
        logger.info("Finishing game: {}", sessionId);

        try {
            Optional<GameSession> sessionOpt = sessionRepo.findOne(sessionId);
            if (sessionOpt.isEmpty()) {
                throw new ChatException("Game session not found");
            }

            GameSession session = sessionOpt.get();

            if (!session.getStatus().equals(GameStatus.IN_PROGRESS)) {
                logger.warn("Game {} already finished with status {}", sessionId, session.getStatus());
                return session;
            }

            // Set end time and calculate duration
            session.setEndTime(LocalDateTime.now());
            calculateAndSetDuration(session);
            session.setStatus(GameStatus.LOST); // Default to lost if not WON

            Optional<GameSession> savedOpt = sessionRepo.update(session);
            if (savedOpt.isEmpty()) {
                throw new ChatException("Failed to save finished game");
            }

            GameSession finished = savedOpt.get();
            notifyGameFinished(finished);

            if (chatServices != null) {
                try {
                    chatServices.domainDataChanged("ranking");
                } catch (Exception e) {
                    logger.warn("Error notifying clients of ranking change: {}", e.getMessage());
                }
            }

            return finished;

        } catch (Exception e) {
            logger.error("Error finishing game: {}", e.getMessage(), e);
            throw new ChatException("Error finishing game: " + e.getMessage());
        }
    }

    @Override
    public List<GameSession> getRanking() throws ChatException {
        logger.debug("Fetching ranking");
        try {
            return sessionRepo.getLeaderboard();
        } catch (Exception e) {
            logger.error("Error fetching ranking: {}", e.getMessage(), e);
            throw new ChatException("Error fetching ranking: " + e.getMessage());
        }
    }

    @Override
    public List<GameSession> getFinishedGamesForUser(String username) throws ChatException {
        logger.debug("Fetching finished games for user: {}", username);
        try {
            return sessionRepo.findCompletedGamesByUsername(username);
        } catch (Exception e) {
            logger.error("Error fetching finished games: {}", e.getMessage(), e);
            throw new ChatException("Error fetching finished games: " + e.getMessage());
        }
    }

    @Override
    public Optional<GameSession> getCurrentGame(String username) throws ChatException {
        logger.debug("Fetching current game for user: {}", username);
        try {
            GameSession session = sessionRepo.findCurrentGameByUsername(username);
            return Optional.ofNullable(session);
        } catch (Exception e) {
            logger.error("Error fetching current game: {}", e.getMessage(), e);
            throw new ChatException("Error fetching current game: " + e.getMessage());
        }
    }

    @Override
    public List<GameMove> getGameMoves(Long sessionId) throws ChatException {
        logger.debug("Fetching moves for session: {}", sessionId);
        try {
            return moveRepo.findMovesBySessionId(sessionId);
        } catch (Exception e) {
            logger.error("Error fetching game moves: {}", e.getMessage(), e);
            throw new ChatException("Error fetching game moves: " + e.getMessage());
        }
    }

    @Override
    public Optional<GameConfiguration> getConfiguration(Long configurationId) throws ChatException {
        logger.debug("Fetching configuration: {}", configurationId);
        try {
            return configRepo.findOne(configurationId);
        } catch (Exception e) {
            logger.error("Error fetching configuration: {}", e.getMessage(), e);
            throw new ChatException("Error fetching configuration: " + e.getMessage());
        }
    }

    @Override
    public List<GameConfigurationCell> getConfigurationCells(Long configurationId) throws ChatException {
        logger.debug("Fetching cells for configuration: {}", configurationId);
        try {
            Iterable<GameConfigurationCell> allCells = cellRepo.findAll();
            List<GameConfigurationCell> result = new ArrayList<>();
            for (GameConfigurationCell cell : allCells) {
                if (cell.getConfiguration().getId().equals(configurationId)) {
                    result.add(cell);
                }
            }
            return result;
        } catch (Exception e) {
            logger.error("Error fetching configuration cells: {}", e.getMessage(), e);
            throw new ChatException("Error fetching configuration cells: " + e.getMessage());
        }
    }

    @Override
    public GameConfigurationCell modifyConfigurationCell(Long cellId, String newCellType) throws ChatException {
        logger.info("Modifying cell {} to type {}", cellId, newCellType);
        try {
            Optional<GameConfigurationCell> cellOpt = cellRepo.findOne(cellId);
            if (cellOpt.isEmpty()) {
                throw new ChatException("Cell not found");
            }

            GameConfigurationCell cell = cellOpt.get();
            CellType newType = CellType.valueOf(newCellType.toUpperCase());
            cell.setCellType(newType);

            Optional<GameConfigurationCell> savedOpt = cellRepo.update(cell);
            if (savedOpt.isEmpty()) {
                throw new ChatException("Failed to update cell");
            }

            return savedOpt.get();

        } catch (Exception e) {
            logger.error("Error modifying configuration cell: {}", e.getMessage(), e);
            throw new ChatException("Error modifying cell: " + e.getMessage());
        }
    }

    // ==================== Helper Methods ====================

    private void calculateAndSetDuration(GameSession session) {
        if (session.getStartTime() != null && session.getEndTime() != null) {
            long durationSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                    session.getStartTime(),
                    session.getEndTime()
            );
            session.setDurationSeconds(durationSeconds);
            logger.debug("Game duration: {} seconds", durationSeconds);
        }
    }

    // TODO: Implement this to validate user exists
    // private User validateUserExists(String username) throws ChatException {
    //     // You'll need to fetch from userRepo
    //     return null;
    // }

    // TODO: Implement board generation if you want dynamic board creation
    // private GameConfiguration generateNewBoard() throws ChatException {
    //     // 1. Create configuration
    //     // 2. Generate 6 traps (at least 1 per column)
    //     // 3. Fill rest with FREE cells
    //     // 4. Save all cells
    //     return null;
    // }
}

