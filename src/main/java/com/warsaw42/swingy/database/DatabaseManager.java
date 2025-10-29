package com.warsaw42.swingy.database;

import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.entity.player.Player;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final String DB_NAME = "data/saves.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_NAME;

    private static final String DB_CONN_FAIL = "Database connection failed";

    static Logger logger = GameLogger.getLogger();

    private DatabaseManager() {
    }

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

    private static int saveMap(Connection conn, Map currentMap) {
        String insertMap = "INSERT INTO maps (size) VALUES (?)";
        int mapId;

        try (PreparedStatement stmt = conn.prepareStatement(insertMap, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, currentMap.getSize());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    mapId = rs.getInt(1);
                } else {
                    throw new SQLException("Failed to get MapID");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return mapId;
    }

    private static int savePlayer(Connection conn, Player player) {
        String insertPlayer = """
                    INSERT INTO players (
                    level, current_xp, required_xp,
                    attack, defense, hitpoints,
                    weapon_eq, armor_eq, helm_eq,
                    name, archetype, pos_x, pos_y
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        int playerId;
        try (PreparedStatement stmt = conn.prepareStatement(insertPlayer, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, player.getLevel());
            stmt.setInt(2, player.getCurrentXP());
            stmt.setInt(3, player.getRequiredXP());
            stmt.setInt(4, player.getAttackPower());
            stmt.setInt(5, player.getDefensePoints());
            stmt.setInt(6, player.getHitPoints());
            stmt.setBoolean(7, player.isWeaponEquipped());
            stmt.setBoolean(8, player.isArmorEquipped());
            stmt.setBoolean(9, player.isHelmEquipped());
            stmt.setString(10, player.getName());
            stmt.setString(11, String.valueOf(player.getClassType()));
            stmt.setInt(12, player.getCoordinates().getX());
            stmt.setInt(13, player.getCoordinates().getY());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    playerId = rs.getInt(1);
                    player.setDbId(playerId);
                } else {
                    throw new SQLException("Failed to get PlayerID");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return playerId;
    }

    private static void updatePlayer(Connection conn, Player player) {
        InputStream uStream = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/update_player.sql"));
        String updateQuery = getSQLString(uStream);

        try (PreparedStatement stmt = conn.prepareStatement(updateQuery)) {
            stmt.setInt(1, player.getLevel());
            stmt.setInt(2, player.getCurrentXP());
            stmt.setInt(3, player.getRequiredXP());
            stmt.setInt(4, player.getAttackPower());
            stmt.setInt(5, player.getDefensePoints());
            stmt.setInt(6, player.getHitPoints());
            stmt.setBoolean(7, player.isWeaponEquipped());
            stmt.setBoolean(8, player.isArmorEquipped());
            stmt.setBoolean(9, player.isHelmEquipped());
            stmt.setString(10, player.getName());
            stmt.setString(11, String.valueOf(player.getClassType()));
            stmt.setInt(12, player.getCoordinates().getX());
            stmt.setInt(13, player.getCoordinates().getY());
            stmt.setInt(14, player.getDbId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update player in database.", e);
        }
    }

    private static void updateMap(Connection conn, Map currentMap, int id) {
        InputStream uStream = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/update_map.sql"));
        String updateQuery = getSQLString(uStream);

        try (PreparedStatement stmt = conn.prepareStatement(updateQuery)) {
            stmt.setInt(1, currentMap.getSize());
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update map in database.", e);
        }
    }

    public static void saveCurrentGameState(Player player, Map currentMap) throws SQLException {
        String insertGameState = "INSERT INTO game_states (player_id, map_id) VALUES (?, ?)";
        String updateGameState = "UPDATE game_states SET map_id = ? WHERE player_id = ?";

        Connection conn = connect();
        assert conn != null;
        conn.setAutoCommit(false);

        try {
            int playerId = player.getDbId();
            int mapId;

            if (playerId == -1) {
                playerId = savePlayer(conn, player);
                mapId = saveMap(conn, currentMap);

                try (PreparedStatement stmt = conn.prepareStatement(insertGameState)) {
                    stmt.setInt(1, playerId);
                    stmt.setInt(2, mapId);
                    stmt.executeUpdate();
                }
            } else {
                updatePlayer(conn, player);

                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT map_id FROM game_states WHERE player_id = ?")) {
                    stmt.setInt(1, playerId);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        mapId = rs.getInt("map_id");
                        updateMap(conn, currentMap, mapId);

                        try (PreparedStatement updateStmt = conn.prepareStatement(updateGameState)) {
                            updateStmt.setInt(1, mapId);
                            updateStmt.setInt(2, playerId);
                            updateStmt.executeUpdate();
                        }
                    } else {
                        mapId = saveMap(conn, currentMap);
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertGameState)) {
                            insertStmt.setInt(1, playerId);
                            insertStmt.setInt(2, mapId);
                            insertStmt.executeUpdate();
                        }
                    }
                }
            }

            conn.commit();
            logger.info("Game state saved successfully");
        } catch (Exception e) {
            conn.rollback();
            logger.log(Level.SEVERE, "Failure during save", e);
        } finally {
            conn.setAutoCommit(true);
        }
    }


    public static Connection connect() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File db = new File(DB_NAME);
        boolean exists = db.exists();

        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            assert conn != null;
            if (!exists) {
                createTables(conn);
            }
            return conn;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, DB_CONN_FAIL, e);
            return null;
        }
    }

    private static String getSQLString(InputStream resource) {
        List<String> lines = new BufferedReader(new InputStreamReader(resource)).lines().toList();
        return String.join("\n", lines);
    }

    private static List<HeroDisplayRecord> buildHeroListFromSet(ResultSet heroSet) throws SQLException {
        List<HeroDisplayRecord> heroList = new ArrayList<>();

        while (heroSet.next()) {
            int id = heroSet.getInt("id");
            String name = heroSet.getString("name");
            String archetype = heroSet.getString("archetype");
            int level = heroSet.getInt("level");
            heroList.add(new HeroDisplayRecord(id, name, archetype, level));
        }
        return heroList;
    }

    public static List<HeroDisplayRecord> buildHeroList() {
        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            assert conn != null;

            try (Statement stmt = conn.createStatement()) {
                InputStream qStream = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/display_hero.sql"));
                String getHeroQuery = getSQLString(qStream);
                ResultSet heroSet = stmt.executeQuery(getHeroQuery);
                return buildHeroListFromSet(heroSet);
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, DB_CONN_FAIL, e);
        }
        return Collections.emptyList();
    }

    private static SelectedGameStateRecord buildGameStateRecord(ResultSet gameStateSet) throws SQLException {
        if (!gameStateSet.next())
            return null;

        int id = gameStateSet.getInt("id");
        String name = gameStateSet.getString("name");
        String archetype = gameStateSet.getString("archetype");
        int level = gameStateSet.getInt("level");
        int currentXp = gameStateSet.getInt("current_xp");
        int requiredXp = gameStateSet.getInt("required_xp");
        int defense = gameStateSet.getInt("defense");
        int attack = gameStateSet.getInt("attack");
        int hp = gameStateSet.getInt("hitpoints");
        boolean armorEq = gameStateSet.getBoolean("armor_eq");
        boolean helmEq = gameStateSet.getBoolean("helm_eq");
        boolean weaponEq = gameStateSet.getBoolean("weapon_eq");
        int posX = gameStateSet.getInt("pos_x");
        int posY = gameStateSet.getInt("pos_y");
        int mapSize = gameStateSet.getInt("size");

        return new SelectedGameStateRecord(id, name, archetype, level, currentXp, requiredXp, defense, attack, hp, armorEq, helmEq, weaponEq, posX, posY, mapSize);
    }

    public static SelectedGameStateRecord buildFullGameState(int id) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL);
            assert conn != null;

            InputStream qStream = Objects.requireNonNull(DatabaseManager.class.getClassLoader().getResourceAsStream("sql/select_hero.sql"));
            String getGameStateQuery = getSQLString(qStream);

            try (PreparedStatement stmt = conn.prepareStatement(getGameStateQuery)) {
                stmt.setInt(1, id);
                ResultSet gameStateSet = stmt.executeQuery();
                return buildGameStateRecord(gameStateSet);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, DB_CONN_FAIL, e);
        }
        return null;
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
