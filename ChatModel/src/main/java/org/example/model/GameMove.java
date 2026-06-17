package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a single move (position choice) made by a player during a game.
 * Stores the coordinates chosen, whether it was a trap, and points awarded.
 */
@jakarta.persistence.Entity
@Table(name = "game_moves")
public class GameMove extends Entity<Long> {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private GameSession session;

    @Column(name = "row", nullable = false)
    private int row;

    @Column(name = "col", nullable = false)
    private int col;

    @Column(name = "column_index", nullable = false)
    private int columnIndex;

    @Column(name = "is_trap", nullable = false)
    private boolean isTrap;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded = 0;

    @Column(name = "played_at", nullable = false)
    private LocalDateTime playedAt;

    public GameMove() {
        super();
    }

    public GameMove(GameSession session, int row, int col, int columnIndex, boolean isTrap, 
                   int pointsAwarded, LocalDateTime playedAt) {
        super();
        this.session = session;
        this.row = row;
        this.col = col;
        this.columnIndex = columnIndex;
        this.isTrap = isTrap;
        this.pointsAwarded = pointsAwarded;
        this.playedAt = playedAt;
    }

    public GameSession getSession() {
        return session;
    }

    public void setSession(GameSession session) {
        this.session = session;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public void setColumnIndex(int columnIndex) {
        this.columnIndex = columnIndex;
    }

    public boolean isTrap() {
        return isTrap;
    }

    public void setTrap(boolean trap) {
        isTrap = trap;
    }

    public int getPointsAwarded() {
        return pointsAwarded;
    }

    public void setPointsAwarded(int pointsAwarded) {
        this.pointsAwarded = pointsAwarded;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(LocalDateTime playedAt) {
        this.playedAt = playedAt;
    }

    @Override
    public String toString() {
        return "GameMove{" +
                "id=" + id +
                ", row=" + row +
                ", col=" + col +
                ", columnIndex=" + columnIndex +
                ", isTrap=" + isTrap +
                ", pointsAwarded=" + pointsAwarded +
                ", playedAt=" + playedAt +
                '}';
    }
}

