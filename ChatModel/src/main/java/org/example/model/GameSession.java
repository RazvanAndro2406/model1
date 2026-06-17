package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a single game session played by a user.
 * Contains the user, configuration, current progress, and final results.
 */
@jakarta.persistence.Entity
@Table(name = "game_sessions")
public class GameSession extends Entity<Long> {

    @Column(name = "username", nullable = false)
    private String username;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "configuration_id", nullable = false)
    private GameConfiguration configuration;

    @Column(name = "current_column", nullable = false)
    private int currentColumn = 1;

    @Column(name = "score", nullable = false)
    private int score = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GameStatus status = GameStatus.IN_PROGRESS;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "duration_seconds")
    private Long durationSeconds;

    public GameSession() {
        super();
    }

    public GameSession(String username, GameConfiguration configuration, LocalDateTime startTime) {
        super();
        this.username = username;
        this.configuration = configuration;
        this.startTime = startTime;
        this.currentColumn = 1;
        this.score = 0;
        this.status = GameStatus.IN_PROGRESS;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public GameConfiguration getConfiguration() {
        return configuration;
    }

    public void setConfiguration(GameConfiguration configuration) {
        this.configuration = configuration;
    }

    public int getCurrentColumn() {
        return currentColumn;
    }

    public void setCurrentColumn(int currentColumn) {
        this.currentColumn = currentColumn;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    @Override
    public String toString() {
        return "GameSession{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", currentColumn=" + currentColumn +
                ", score=" + score +
                ", status=" + status +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", durationSeconds=" + durationSeconds +
                '}';
    }
}

