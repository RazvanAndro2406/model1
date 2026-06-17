-- Game 5x5 - Database schema and initial data
-- Run this script on your database to set up tables and sample data

-- Table for game configurations (board setups)
CREATE TABLE IF NOT EXISTS game_configurations (
    id BIGINT PRIMARY KEY autoincrement,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table for individual cells in a configuration
CREATE TABLE IF NOT EXISTS game_configuration_cells (
    id BIGINT PRIMARY KEY autoincrement,
    configuration_id BIGINT NOT NULL,
    row INT NOT NULL,
    col INT NOT NULL,
    cell_type VARCHAR(10) NOT NULL,
    FOREIGN KEY (configuration_id) REFERENCES game_configurations(id) ON DELETE CASCADE,
    CONSTRAINT   uk_config_cell UNIQUE (configuration_id, row, col)
);

-- Table for game sessions (individual games played by users)
CREATE TABLE IF NOT EXISTS game_sessions (
    id BIGINT PRIMARY KEY autoincrement,
    username VARCHAR(255) NOT NULL,
    configuration_id BIGINT NOT NULL,
    current_column INT NOT NULL DEFAULT 1,
    score INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NULL,
    duration_seconds BIGINT NULL,
    FOREIGN KEY (configuration_id) REFERENCES game_configurations(id),
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
);

-- Table for moves/choices made during a game
CREATE TABLE IF NOT EXISTS game_moves (
    id BIGINT PRIMARY KEY autoincrement,
    session_id BIGINT NOT NULL,
    row INT NOT NULL,
    col INT NOT NULL,
    column_index INT NOT NULL,
    is_trap BOOLEAN NOT NULL,
    points_awarded INT NOT NULL DEFAULT 0,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE
);

-- ============================================
-- SAMPLE DATA: Default board configuration
-- ============================================

-- Insert default game configuration
INSERT INTO game_configurations (name, active) VALUES ('Default Configuration 1', TRUE);

-- Configuration 1: Traps at specific positions (6 total, min 1 per column)
-- Column 0: (0,0), (1,0)
-- Column 1: (2,1), (3,1)
-- Column 2: (4,2)
-- Column 3: (1,3)
-- Column 4: (3,4)

-- Column 0 (cells 0-4, row-wise)
INSERT INTO game_configuration_cells (configuration_id, row, col, cell_type) VALUES
    (last_insert_rowid(), 0, 0, 'TRAP'),  -- Trap
    (last_insert_rowid(), 1, 0, 'TRAP'),  -- Trap
    (last_insert_rowid(), 2, 0, 'FREE'),
    (last_insert_rowid(), 3, 0, 'FREE'),
    (last_insert_rowid(), 4, 0, 'FREE');

-- Column 1
INSERT INTO game_configuration_cells (configuration_id, row, col, cell_type) VALUES
    (last_insert_rowid(), 0, 1, 'FREE'),
    (last_insert_rowid(), 1, 1, 'FREE'),
    (last_insert_rowid(), 2, 1, 'TRAP'),  -- Trap
    (last_insert_rowid(), 3, 1, 'TRAP'),  -- Trap
    (last_insert_rowid(), 4, 1, 'FREE');

-- Column 2
INSERT INTO game_configuration_cells (configuration_id, row, col, cell_type) VALUES
    (last_insert_rowid(), 0, 2, 'FREE'),
    (last_insert_rowid(), 1, 2, 'FREE'),
    (last_insert_rowid(), 2, 2, 'FREE'),
    (last_insert_rowid(), 3, 2, 'FREE'),
    (last_insert_rowid(), 4, 2, 'TRAP');  -- Trap

-- Column 3
INSERT INTO game_configuration_cells (configuration_id, row, col, cell_type) VALUES
    (last_insert_rowid(), 0, 3, 'FREE'),
    (last_insert_rowid(), 1, 3, 'TRAP'),  -- Trap
    (last_insert_rowid(), 2, 3, 'FREE'),
    (last_insert_rowid(), 3, 3, 'FREE'),
    (last_insert_rowid(), 4, 3, 'FREE');

-- Column 4
INSERT INTO game_configuration_cells (configuration_id, row, col, cell_type) VALUES
    (last_insert_rowid(), 0, 4, 'FREE'),
    (last_insert_rowid(), 1, 4, 'FREE'),
    (last_insert_rowid(), 2, 4, 'FREE'),
    (last_insert_rowid(), 3, 4, 'TRAP'),  -- Trap
    (last_insert_rowid(), 4, 4, 'FREE');

-- ============================================
-- Verification queries
-- ============================================

-- Count traps per column (should be at least 1 per column)
SELECT col, COUNT(*) as trap_count FROM game_configuration_cells
WHERE cell_type = 'TRAP' AND configuration_id = last_insert_rowid()
GROUP BY col ORDER BY col;

-- Total trap count (should be 6)
SELECT COUNT(*) as total_traps FROM game_configuration_cells
WHERE cell_type = 'TRAP' AND configuration_id = last_insert_rowid();

