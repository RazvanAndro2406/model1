package org.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a game board configuration with traps.
 * A configuration consists of 5 rows x 5 columns grid.
 */
@jakarta.persistence.Entity
@Table(name = "game_configurations")
public class GameConfiguration extends Entity<Long> {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public GameConfiguration() {
        super();
    }

    public GameConfiguration(String name, LocalDateTime createdAt) {
        super();
        this.name = name;
        this.createdAt = createdAt;
        this.active = true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "GameConfiguration{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", createdAt=" + createdAt +
                ", active=" + active +
                '}';
    }
}

