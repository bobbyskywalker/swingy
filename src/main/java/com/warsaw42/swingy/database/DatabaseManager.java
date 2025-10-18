package com.warsaw42.swingy.database;

import com.warsaw42.swingy.panel.GamePanel;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final String DB_NAME = "saves.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_NAME;

    static Logger logger = GamePanel.getLogger();

    private DatabaseManager() {}

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            logger.setLevel(Level.INFO);
            logger.info("SQLite JDBC driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            logger.setLevel(Level.SEVERE);
            logger.severe("SQLite JDBC driver load failed");
            logger.severe(Arrays.toString(e.getStackTrace()));
        }
    }

    public static Connection connect() {
        boolean exists = new File(DB_NAME).exists();

        if (exists) {
            logger.info("Database already exists. Proceeding.");
        } else {
            logger.info("Database file not found — will be created.");
        }

        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            if (!exists) {
                assert conn != null;
                createTables(conn);
            }
            return conn;

        } catch (SQLException e) {
            logger.setLevel(Level.SEVERE);
            logger.severe(Arrays.toString(e.getStackTrace()));
            return null;
        }
    }

    private static String getSQLString(InputStream resource) {
        List<String> lines = new BufferedReader(new InputStreamReader(resource)).lines().toList();
        return String.join("\n", lines);
    }

    private static String[] loadSchemaSQL() {
        InputStream r1 = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/game_states.sql"));
        String statesSchema = getSQLString(r1);
        InputStream r2 = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/players.sql"));
        String playersSchema = getSQLString(r2);
        InputStream r3 = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/maps.sql"));
        String mapsSchema = getSQLString(r3);
        return new String[]{statesSchema, playersSchema, mapsSchema};
    }

    private static void createTables(Connection conn) throws SQLException {
        try {
            try (Statement stmt = conn.createStatement()) {
                String[] schemas = loadSchemaSQL();
                for (String s : schemas)
                    stmt.executeUpdate(s);
            }
        } catch (SQLException e) {
            logger.setLevel(Level.SEVERE);
            logger.severe(Arrays.toString(e.getStackTrace()));
        }
    }
}
