package org.example.chatclientfx.gui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.example.model.GameConfigurationCell;
import org.example.model.GameSession;
import org.example.model.LeaderboardEntry;
import org.example.model.MoveResult;
import org.example.model.User;
import org.example.services.ChatException;
import org.example.services.IChatObserver;
import org.example.services.IChatServices;

import java.util.List;

public class MainController implements IChatObserver {

    private IChatServices server;
    private User currentUser;

    // Starea jocului curent
    private Long currentSessionId;
    private int currentColumn; // Următoarea coloană care trebuie apăsată (0-4)
    private Button[][] boardButtons = new Button[5][5];

    @FXML private Label lblWelcome;
    @FXML private Label lblStatus;
    @FXML private Button btnStartGame;
    @FXML private Button btnLogout;
    @FXML private GridPane gameBoardGrid;
    @FXML private TextArea txtLeaderboard;

    public void setServerAndUser(IChatServices server, User user) {
        this.server = server;
        this.currentUser = user;
        lblWelcome.setText("Alias: " + user.getId());

        initializeBoard(); // Desenăm grid-ul 5x5
        fetchInitialLeaderboard(); // Cerem clasamentul la logare
    }

    // ---------------- UI & BOARD GENERATION ----------------

    private void initializeBoard() {
        gameBoardGrid.getChildren().clear();
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                Button btn = new Button("?");
                btn.setPrefSize(60, 60);
                btn.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                btn.setDisable(true); // Oprite până dă Start

                final int row = r;
                final int col = c;
                btn.setOnAction(e -> handleCellClick(row, col));

                boardButtons[r][c] = btn;
                gameBoardGrid.add(btn, c, r); // GridPane.add(Node, colIndex, rowIndex)
            }
        }
    }

    private void enableColumn(int colIndex) {
        // Oprește toate butoanele de pe tabla
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boardButtons[r][c].setDisable(true);
            }
        }
        // Dacă coloana e validă, activează doar butoanele de pe acea coloană
        if (colIndex >= 0 && colIndex < 5) {
            for (int r = 0; r < 5; r++) {
                boardButtons[r][colIndex].setDisable(false);
            }
        }
    }

    // ---------------- ACTIUNI JUCATOR ----------------

    @FXML
    void handleStartGame(ActionEvent event) {
        try {
            GameSession session = server.startGame(currentUser);
            currentSessionId = session.getId();
            currentColumn = 0; // Începem de la prima coloană (index 0)

            // Resetăm culorile și textul tablei
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    boardButtons[r][c].setText("?");
                    boardButtons[r][c].setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 16px;");
                }
            }

            lblStatus.setText("Joc început! Alege o căsuță pe coloana 1.");
            lblStatus.setStyle("-fx-text-fill: #27ae60;"); // Verde
            btnStartGame.setDisable(true);

            enableColumn(currentColumn); // Lasă jucătorul să apese doar pe prima coloană

        } catch (ChatException e) {
            Util.showWarning("Eroare Joc", "Nu am putut porni jocul: " + e.getMessage());
        }
    }

    private void handleCellClick(int row, int col) {
        try {
            // Trimitem mutarea la server
            MoveResult result = server.choosePosition(currentUser, currentSessionId, row, col);

            Button clickedBtn = boardButtons[row][col];

            if (result.isGameOver()) {
                if (result.isHitTrap()) {
                    // JOC PIERDUT
                    clickedBtn.setText("X");
                    clickedBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 16px;"); // Rosu
                    lblStatus.setText("Ai călcat pe o capcană! Ai pierdut. Puncte: " + result.getPuncteAcumulate());
                    lblStatus.setStyle("-fx-text-fill: #c0392b;");
                } else {
                    // JOC CÂȘTIGAT (A ajuns la ultima coloană și nu e capcană)
                    clickedBtn.setText("OK");
                    clickedBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 16px;"); // Verde
                    lblStatus.setText("Felicitări! Ai terminat tabla. Puncte finale: " + result.getPuncteAcumulate());
                    lblStatus.setStyle("-fx-text-fill: #27ae60;");
                }

                enableColumn(-1); // Oprește toată tabla
                btnStartGame.setDisable(false); // Permite un nou joc
                btnStartGame.setText("Joacă din nou");

                // Arătăm unde erau capcanele (Cerință barem)
                revelTraps(result.getTraps());

            } else {
                // JOCUL CONTINUĂ (Mutare corectă)
                clickedBtn.setText("OK");
                clickedBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 16px;");
                lblStatus.setText("Corect! Puncte: " + result.getPuncteAcumulate() + ". Alege de pe coloana " + (col + 2));

                currentColumn++;
                enableColumn(currentColumn); // Avansăm la coloana următoare
            }

        } catch (ChatException e) {
            Util.showWarning("Eroare Mutare", e.getMessage());
        }
    }

    private void revelTraps(List<GameConfigurationCell> traps) {
        if (traps == null) return;
        for (GameConfigurationCell trap : traps) {
            Button btn = boardButtons[trap.getRow()][trap.getCol()];
            // Nu suprascriem butonul pe care tocmai l-a apasat jucatorul
            if (btn.getText().equals("?")) {
                btn.setText("O");
                btn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 16px;"); // Portocaliu pt capcane
            }
        }
    }

    // ---------------- LEADERBOARD / OBSERVER ----------------

    private void fetchInitialLeaderboard() {
        try {
            List<LeaderboardEntry> initialBoard = server.getLeaderboard();
            updateLeaderboardUI(initialBoard);
        } catch (ChatException e) {
            e.printStackTrace();
        }
    }

    // Asta vine asincron de la Server (Push)
    @Override
    public void leaderboardUpdated(List<LeaderboardEntry> newLeaderboard) throws ChatException {
        Platform.runLater(() -> {
            updateLeaderboardUI(newLeaderboard);
        });
    }

    private void updateLeaderboardUI(List<LeaderboardEntry> leaderboard) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-10s | %-10s | %-10s\n", "ALIAS", "PUNCTE", "DURATĂ (s)"));
        sb.append("---------------------------------------\n");

        int place = 1;
        for (LeaderboardEntry entry : leaderboard) {
            sb.append(String.format("%d. %-8s | %-10d | %-10d\n", place, entry.getAlias(), entry.getPuncte(), entry.getDurata()));
            place++;
        }
        txtLeaderboard.setText(sb.toString());
    }

    // ---------------- LOGOUT ----------------

    @FXML
    void handleLogout(ActionEvent event) {
        if (server != null && currentUser != null) {
            try {
                server.logout(currentUser, this);
            } catch (ChatException e) {
                e.printStackTrace();
            }
        }
        Stage stage = (Stage) btnLogout.getScene().getWindow();
        stage.close();
    }
}