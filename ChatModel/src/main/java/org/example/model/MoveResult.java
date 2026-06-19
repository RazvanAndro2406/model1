package org.example.model;

import java.io.Serializable;
import java.util.List;

public class MoveResult implements Serializable {
    private boolean gameOver;
    private boolean hitTrap;
    private int puncteAcumulate;
    private List<GameConfigurationCell> traps; // Se trimite doar la finalul jocului

    public MoveResult(boolean gameOver, boolean hitTrap, int puncteAcumulate, List<GameConfigurationCell> traps) {
        this.gameOver = gameOver;
        this.hitTrap = hitTrap;
        this.puncteAcumulate = puncteAcumulate;
        this.traps = traps;
    }
    // Adaugă Getteri și Setteri
    public boolean isGameOver() { return gameOver; }
    public boolean isHitTrap() { return hitTrap; }
    public int getPuncteAcumulate() { return puncteAcumulate; }
    public List<GameConfigurationCell> getTraps() { return traps; }
}