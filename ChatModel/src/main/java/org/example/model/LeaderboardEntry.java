package org.example.model;
import java.io.Serializable;

public class LeaderboardEntry implements Serializable {
    private String alias;
    private int puncte;
    private long durata; // in secunde

    public LeaderboardEntry(String alias, int puncte, long durata) {
        this.alias = alias;
        this.puncte = puncte;
        this.durata = durata;
    }
    // Adaugă Getteri și Setteri
    public String getAlias() { return alias; }
    public int getPuncte() { return puncte; }
    public long getDurata() { return durata; }
}