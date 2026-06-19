package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.*;
import org.example.repository.*;
import org.example.services.ChatException;
import org.example.services.IChatObserver;
import org.example.services.IChatServices;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class GameServiceImpl implements IChatServices {
    private static final Logger logger = LogManager.getLogger(GameServiceImpl.class);

    private final IGameConfigurationRepository configRepo;
    private final IGameConfigurationCellRepository cellRepo;
    private final IGameSessionRepository sessionRepo;
    private final IGameMoveRepository moveRepo;
    private final IUserRepository userRepo;

    // Lista clienților conectați pentru a le trimite update-uri de clasament
    private final Map<String, IChatObserver> loggedClients = new ConcurrentHashMap<>();

    private static final int BOARD_ROWS = 5;
    private static final int BOARD_COLS = 5;
    private static final int TOTAL_TRAPS = 6;

    public GameServiceImpl(IGameConfigurationRepository configRepo,
                           IGameConfigurationCellRepository cellRepo,
                           IGameSessionRepository sessionRepo,
                           IGameMoveRepository moveRepo,
                           IUserRepository userRepo) {
        this.configRepo = configRepo;
        this.cellRepo = cellRepo;
        this.sessionRepo = sessionRepo;
        this.moveRepo = moveRepo;
        this.userRepo = userRepo;
        logger.info("GameServiceImpl (IChatServices) a fost initializat.");
    }

    // ==================== LOGIN / LOGOUT ====================

    @Override
    public synchronized void login(User user, IChatObserver client) throws ChatException {
        // Verificăm parola / existența (dacă vrei, poți face apel la userRepo)
        loggedClients.put(user.getId(), client);
        logger.info("User logat: " + user.getId());
    }

    @Override
    public synchronized void logout(User user, IChatObserver client) throws ChatException {
        loggedClients.remove(user.getId());
        logger.info("User delogat: " + user.getId());
    }

    // ==================== LOGICA DE JOC ====================

    @Override
    public GameSession startGame(User user) throws ChatException {
        try {
            // 1. Generăm o tablă complet nouă și aleatorie
            GameConfiguration config = generateNewBoard();

            // 2. Creăm sesiunea de joc
            GameSession session = new GameSession(user.getId(), config, LocalDateTime.now());
            session.setStatus(GameStatus.IN_PROGRESS);
            session.setScore(0);
            session.setCurrentColumn(1);

            Optional<GameSession> savedOpt = sessionRepo.save(session);
            if (savedOpt.isEmpty()) {
                throw new ChatException("Eroare la salvarea sesiunii de joc.");
            }
            return savedOpt.get();

        } catch (Exception e) {
            logger.error("Eroare la start game: ", e);
            throw new ChatException("Eroare: " + e.getMessage());
        }
    }

    @Override
    public MoveResult choosePosition(User user, Long sessionId, int row, int col) throws ChatException {
        try {
            GameSession session = sessionRepo.findOne(sessionId)
                    .orElseThrow(() -> new ChatException("Sesiunea nu exista"));

            // Validăm celula aleasă
            List<GameConfigurationCell> cells = getConfigurationCells(session.getConfiguration().getId());
            boolean isTrap = cells.stream().anyMatch(c -> c.getRow() == row && c.getCol() == col && c.getCellType() == CellType.TRAP);

            int currentColumn = col + 1; // col e de la 0 la 4, noi afișăm 1-5
            int pointsAwarded = isTrap ? 0 : (2 * currentColumn);

            // Salvăm mutarea
            GameMove move = new GameMove(session, row, col, currentColumn, isTrap, pointsAwarded, LocalDateTime.now());
            moveRepo.save(move);

            List<GameConfigurationCell> trapsToReveal = null;

            if (isTrap) {
                // A CALCAT PE CAPCANA -> JOC PIERDUT
                session.setStatus(GameStatus.LOST);
                session.setEndTime(LocalDateTime.now());
                calculateAndSetDuration(session);

                trapsToReveal = cells.stream().filter(c -> c.getCellType() == CellType.TRAP).collect(Collectors.toList());
            } else {
                // MUTARE BUNA
                session.setScore(session.getScore() + pointsAwarded);

                if (currentColumn == BOARD_COLS) {
                    // A TRECUT DE ULTIMA COLOANA -> JOC CASTIGAT
                    session.setStatus(GameStatus.WON);
                    session.setEndTime(LocalDateTime.now());
                    calculateAndSetDuration(session);
                    trapsToReveal = cells.stream().filter(c -> c.getCellType() == CellType.TRAP).collect(Collectors.toList());
                } else {
                    session.setCurrentColumn(currentColumn + 1);
                }
            }

            sessionRepo.update(session);

            // Daca jocul s-a terminat, trimitem noul clasament TUTUROR!
            if (session.getStatus() != GameStatus.IN_PROGRESS) {
                notifyRankingUpdated();
                return new MoveResult(true, isTrap, session.getScore(), trapsToReveal);
            }

            // Jocul continua
            return new MoveResult(false, false, session.getScore(), null);

        } catch (Exception e) {
            logger.error("Eroare la choosePosition: ", e);
            throw new ChatException("Eroare: " + e.getMessage());
        }
    }

    @Override
    public List<LeaderboardEntry> getLeaderboard() throws ChatException {
        try {
            // Presupunem că ai o metodă în sessionRepo care aduce jocurile gata finalizate
            List<GameSession> finishedGames = sessionRepo.getLeaderboard(); // sau findAll() și filtrezi

            return finishedGames.stream()
                    .filter(s -> s.getStatus() != GameStatus.IN_PROGRESS)
                    .map(s -> new LeaderboardEntry(s.getUsername(), s.getScore(), s.getDurationSeconds()))
                    .sorted(Comparator.comparing(LeaderboardEntry::getPuncte).reversed()
                            .thenComparing(LeaderboardEntry::getDurata))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ChatException("Eroare getLeaderboard: " + e.getMessage());
        }
    }

    // ==================== METODE AJUTĂTOARE ====================

    private void notifyRankingUpdated() {
        try {
            List<LeaderboardEntry> ranking = getLeaderboard();
            for (IChatObserver client : loggedClients.values()) {
                try {
                    client.leaderboardUpdated(ranking);
                } catch (ChatException e) {
                    logger.warn("Nu s-a putut notifica un client.");
                }
            }
        } catch (ChatException e) {
            logger.error("Eroare la extragerea clasamentului pentru notificare.", e);
        }
    }

    private GameConfiguration generateNewBoard() throws Exception {
        GameConfiguration config = new GameConfiguration();
        GameConfiguration savedConfig = configRepo.save(config).orElseThrow(() -> new Exception("Nu am putut salva config."));

        Random random = new Random();
        List<GameConfigurationCell> traps = new ArrayList<>();

        // Minim o capcană pe fiecare coloană (0-4)
        for (int col = 0; col < BOARD_COLS; col++) {
            int row = random.nextInt(BOARD_ROWS);
            traps.add(new GameConfigurationCell(savedConfig, row, col, CellType.TRAP));
        }

        // A 6-a capcană, asigurându-ne că nu se suprapune
        while (traps.size() < TOTAL_TRAPS) {
            int extraRow = random.nextInt(BOARD_ROWS);
            int extraCol = random.nextInt(BOARD_COLS);
            boolean exists = traps.stream().anyMatch(t -> t.getRow() == extraRow && t.getCol() == extraCol);
            if (!exists) {
                traps.add(new GameConfigurationCell(savedConfig, extraRow, extraCol, CellType.TRAP));
            }
        }

        for (GameConfigurationCell trap : traps) {
            cellRepo.save(trap);
        }
        return savedConfig;
    }

    private List<GameConfigurationCell> getConfigurationCells(Long configurationId) {
        List<GameConfigurationCell> result = new ArrayList<>();
        for (GameConfigurationCell cell : cellRepo.findAll()) {
            if (cell.getConfiguration().getId().equals(configurationId)) {
                result.add(cell);
            }
        }
        return result;
    }

    private void calculateAndSetDuration(GameSession session) {
        if (session.getStartTime() != null && session.getEndTime() != null) {
            long durationSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                    session.getStartTime(),
                    session.getEndTime()
            );
            session.setDurationSeconds(durationSeconds);
        }
    }
}