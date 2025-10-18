CREATE TABLE IF NOT EXISTS game_states (
                                           id INTEGER PRIMARY KEY AUTOINCREMENT,
                                           player_id INTEGER NOT NULL,
                                           map_id INTEGER NOT NULL,
                                           FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (map_id) REFERENCES maps(id) ON DELETE CASCADE
    );
