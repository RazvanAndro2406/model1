package org.example.model;

import jakarta.persistence.*;

/**
 * Represents a single cell in a game configuration.
 * Each cell has a position (row, col) and a type (TRAP or FREE).
 */
@jakarta.persistence.Entity
@Table(name = "game_configuration_cells", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"configuration_id", "row", "col"})
})
public class GameConfigurationCell extends Entity<Long> {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "configuration_id", nullable = false)
    private GameConfiguration configuration;

    @Column(name = "row", nullable = false)
    private int row;

    @Column(name = "col", nullable = false)
    private int col;

    @Enumerated(EnumType.STRING)
    @Column(name = "cell_type", nullable = false)
    private CellType cellType;

    public GameConfigurationCell() {
        super();
    }

    public GameConfigurationCell(GameConfiguration configuration, int row, int col, CellType cellType) {
        super();
        this.configuration = configuration;
        this.row = row;
        this.col = col;
        this.cellType = cellType;
    }

    public GameConfiguration getConfiguration() {
        return configuration;
    }

    public void setConfiguration(GameConfiguration configuration) {
        this.configuration = configuration;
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

    public CellType getCellType() {
        return cellType;
    }

    public void setCellType(CellType cellType) {
        this.cellType = cellType;
    }

    @Override
    public String toString() {
        return "GameConfigurationCell{" +
                "id=" + id +
                ", row=" + row +
                ", col=" + col +
                ", cellType=" + cellType +
                '}';
    }
}

