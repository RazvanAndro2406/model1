package org.example.rest;

import org.example.model.GameConfigurationCell;
import org.example.model.GameMove;
import org.example.model.GameSession;
import org.example.notification.ChatNotificationService;
import org.example.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/mpp/games")
public class GameControllerRest {

    private IGameConfigurationRepository gameConfigurationRepository;
    private IGameConfigurationCellRepository gameConfigurationCellRepository;
    private IGameSessionRepository gameSessionRepository;
    private IGameMoveRepository gameMoveRepository;

    @Autowired
    private ChatNotificationService notificationService;

    @PostConstruct
    public void init() {
        // Initialize repositories after Spring context is ready
        this.gameConfigurationRepository = new GameConfigurationRepository();
        this.gameConfigurationCellRepository = new GameConfigurationCellRepository();
        this.gameSessionRepository = new GameSessionRepository();
        this.gameMoveRepository = new GameMoveRepository();
    }

    // REST 1: Get all finished games for a user where they reached column 5 (WON)
    @GetMapping("/finished/{username}")
    public ResponseEntity<?> getFinishedGamesForUser(@PathVariable String username) {
        try {
            List<GameSession> sessions = gameSessionRepository.findCompletedGamesByUsername(username);
            // filter only WON (reached column 5)
            List<GameSession> won = sessions.stream()
                    .filter(s -> s.getStatus() != null && s.getStatus().name().equals("WON"))
                    .collect(Collectors.toList());
            return new ResponseEntity<>(won, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // REST 2: Modify a configuration cell type
    @PostMapping("/configurations/{configId}/cells/{cellId}")
    public ResponseEntity<?> modifyConfigurationCell(@PathVariable Long configId, @PathVariable Long cellId,
                                                     @RequestBody GameConfigurationCell change) {
        try {
            Optional<GameConfigurationCell> cellOpt = gameConfigurationCellRepository.findOne(cellId);
            if (cellOpt.isEmpty()) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            GameConfigurationCell cell = cellOpt.get();
            if (!cell.getConfiguration().getId().equals(configId)) {
                return new ResponseEntity<>("Cell does not belong to configuration", HttpStatus.BAD_REQUEST);
            }
            // Expect change.getCellType() to be set to TRAP or FREE
            if (change.getCellType() == null) {
                return new ResponseEntity<>("Missing cellType in body", HttpStatus.BAD_REQUEST);
            }
            cell.setCellType(change.getCellType());
            gameConfigurationCellRepository.update(cell);
            // notify via websocket
            if (notificationService != null) {
                notificationService.dataUpdated();
            }
            return new ResponseEntity<>(cell, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

