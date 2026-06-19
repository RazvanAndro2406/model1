package org.example.jsonprotocol;
import org.example.model.GameSession;
import org.example.model.LeaderboardEntry;
import org.example.model.MoveResult;

public class Response {
    private ResponseType type;
    private String errorMessage;

    // Câmpurile prin care trimitem date de joc inapoi la client
    private GameSession gameSession;
    private MoveResult moveResult;
    private LeaderboardEntry[] leaderboardEntries;

    public Response() {}

    public ResponseType getType() { return type; }
    public void setType(ResponseType type) { this.type = type; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public GameSession getGameSession() { return gameSession; }
    public void setGameSession(GameSession gameSession) { this.gameSession = gameSession; }
    public MoveResult getMoveResult() { return moveResult; }
    public void setMoveResult(MoveResult moveResult) { this.moveResult = moveResult; }
    public LeaderboardEntry[] getLeaderboardEntries() { return leaderboardEntries; }
    public void setLeaderboardEntries(LeaderboardEntry[] leaderboardEntries) { this.leaderboardEntries = leaderboardEntries; }
}