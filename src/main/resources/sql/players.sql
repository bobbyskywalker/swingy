CREATE TABLE IF NOT EXISTS players (
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       level INTEGER,
                                       current_xp INTEGER,
                                       required_xp INTEGER,
                                       attack INTEGER,
                                       defense INTEGER,
                                       hitpoints INTEGER,
                                       weapon_eq BOOLEAN,
                                       armor_eq BOOLEAN,
                                       helm_eq BOOLEAN,
                                       name TEXT,
                                       archetype TEXT,
                                       pos_x INTEGER,
                                       pos_y INTEGER
);