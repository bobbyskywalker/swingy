package com.warsaw42.swingy.panel;

import com.warsaw42.swingy.controller.GuiController;
import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.database.DatabaseManager;
import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.database.SelectedGameStateRecord;
import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.entity.player.PlayerBuilder;
import com.warsaw42.swingy.util.GameMessenger;
import com.warsaw42.swingy.view.ConsoleView;
import com.warsaw42.swingy.view.GuiView;
import com.warsaw42.swingy.view.View;
import com.warsaw42.swingy.entity.villain.Villain;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The highest level interface for the game.
 * Serves as the MVC controller.
 * Delegates logic to the selected view.
 */
public class GamePanel {
    public enum GameState {
        MENU, HERO_CREATION, HERO_SELECTION, GAMEPLAY, GAME_OVER, GAME_WON
    }

    private static final Logger logger = GameLogger.getLogger();
    private static final Random randomGen = new Random();

    private static boolean running = true;
    private static GameState currentGameState = GameState.MENU;
    private static View currentView;
    private static Player player;
    static List<HeroDisplayRecord> heroList;
    private static boolean heroListInit = true;
    private static boolean mapInit = true;
    private static Map currentMap;


    public static void switchViewMode() {
        if (currentView instanceof GuiView guiView) {
            guiView.dispose();
            currentView = new ConsoleView();
        } else {
            // Dispose old console view to stop blocking Scanner thread
            if (currentView instanceof ConsoleView cv)
                cv.dispose();

            SwingUtilities.invokeLater(() -> currentView = new GuiView());
        }

        // Resync immediately with current state
        resyncCurrentState();
    }

    private static void resyncCurrentState() {
        try {
            switch (currentGameState) {
                case MENU -> currentView.drawMenu();
                case HERO_CREATION -> currentView.runHeroCreation();
                case HERO_SELECTION -> currentView.runHeroLoading(heroList);
                case GAMEPLAY -> currentView.runGame(player, currentMap);
                case GAME_OVER -> currentView.runGameOver(player);
                case GAME_WON -> currentView.runGameWon(player);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isHeroIdInDatabase(int id) {
        for (HeroDisplayRecord h : heroList) {
            if (h.id() == id)
                return true;
        }
        return false;
    }

    public static void loadHero(int id) {
        SelectedGameStateRecord state = DatabaseManager.buildFullGameState(id);
        assert state != null;
        player = new PlayerBuilder()
                .setDbId(state.id())
                .setName(state.name())
                .setClassType(state.archetype())
                .setLevel(state.level())
                .setCurrentXP(state.currentXp())
                .setRequiredXP(state.requiredXp())
                .setDefensePoints(state.defense())
                .setAttackPower(state.attack())
                .setHitPoints(state.hp())
                .setArmorEquipped(state.armor_eq())
                .setHelmEquipped(state.helm_eq())
                .setWeaponEquipped(state.weapon_eq())
                .setCoordinates(new Coordinates(state.posX(), state.posY()))
                .build();

        currentMap = new Map(state.mapSize());
        currentMap.spawnVillains(player.getLevel());
        mapInit = false;
        currentGameState = GameState.GAMEPLAY;
    }

    public static void saveCurrentGameState() {
        try {
            DatabaseManager.saveCurrentGameState(player, currentMap);
        } catch (Exception e) {
            logger.setLevel(Level.SEVERE);
            logger.severe("saveCurrentGameState failed: " + Arrays.toString(e.getStackTrace()));
        }
    }

    public static void generateMap() {
        int playerLevel = player.getLevel();
        int mapSize = (playerLevel - 1) * 5 + 10 - (playerLevel % 2);
        currentMap = new Map(mapSize);
        player.setCoordinates(new Coordinates(mapSize / 2, mapSize / 2));
        currentMap.spawnVillains(playerLevel);
    }

    private static void runMenu() {
        currentView.drawMenu();
    }

    private static void runHeroCreation() {
        currentView.runHeroCreation();
    }

    public static boolean checkGameOver() {
        if (player.getHitPoints() <= 0) {
            currentGameState = GameState.GAME_OVER;
            return true;
        }

        Coordinates playerPos = player.getCoordinates();
        int playerX = playerPos.getX();
        int playerY = playerPos.getY();
        if ((playerX == 0 || playerY == 0 || playerY == currentMap.getSize() - 1 || playerX == currentMap.getSize() - 1) && !player.isInFight()) {
            currentGameState = GameState.GAME_WON;
            return true;
        }
        return false;
    }

    private static void runHeroSelection() {
        if (heroListInit) {
            heroList = DatabaseManager.buildHeroList();
            heroListInit = false;
        }
        currentView.runHeroLoading(heroList);
    }

    private static void runGame() {
        if (mapInit) {
            generateMap();
            mapInit = false;
        }
        currentView.runGame(player, currentMap);
    }

    private static void runGameWon() throws InterruptedException {
        currentView.runGameWon(player);
    }

    private static void runGameOver() throws InterruptedException {
        currentView.runGameOver(player);
    }

    /**
     * The game state handler delegates the logic to the currently selected View instance.
     */
    public static void handleGameState() throws InterruptedException {
        while (running) {
            switch (currentGameState) {
                case MENU -> runMenu();
                case HERO_CREATION -> runHeroCreation();
                case HERO_SELECTION -> runHeroSelection();
                case GAMEPLAY -> { runGame(); heroListInit = true; }
                case GAME_OVER -> { runGameOver(); mapInit = true; }
                case GAME_WON -> { runGameWon(); mapInit = true; }
            }
        }
    }

    /**
     * @return true means a successful run, false means fight
     */
    public static boolean simPlayerRun() {
        return randomGen.nextBoolean();
    }

    /**
     * @return true means a fight won, false - lost
     */
    public static boolean simFight(Player player, Villain villain, @Nullable GuiController parent) {
        int playerAttack = player.getAttackPower();
        int playerDefense = player.getDefensePoints();
        int playerLevel = player.getLevel();
        int villainPower = villain.getPower();

        double playerLuck = 0.9 + randomGen.nextDouble() * 0.2;
        double villainLuck = 0.9 + randomGen.nextDouble() * 0.2;

        // steady growth as they call it
        double playerScaling = 1.1 + (playerLevel * 0.10);
        double playerCombatPower = ((playerAttack * 1.1) + (playerDefense * 0.9))
                * playerScaling * playerLuck;

        // villain growth
        double villainScaling = 1.6 + (playerLevel * 0.15);
        double villainCombatPower = villainPower * villainScaling * villainLuck;

        // unpredictability ;)
        playerCombatPower *= 0.9 + randomGen.nextDouble() * 0.2;
        villainCombatPower *= 0.9 + randomGen.nextDouble() * 0.2;

        String fightBreakdown = String.format(GameMessenger.FIGHT_BREAKDOWN,
                playerCombatPower, villainCombatPower);

        if (parent == null) {
            GameMessenger.println(fightBreakdown);
        } else {
            parent.printTextAreaGameMsg(fightBreakdown);
        }

        return playerCombatPower >= villainCombatPower;
    }

    public static String simItemDrop() {
        final String[] options = {"SWORD", "ARMOR", "HELM"};
        double dropChance = 0.15;
        if (randomGen.nextDouble() < dropChance) {
            return options[randomGen.nextInt(options.length)];
        }
        return null;
    }

    public static void levelPlayerUp() {
        int newLevel = player.getLevel() + 1;
        player.setLevel(newLevel);

        int newXP = newLevel * 1000 + (newLevel - 1) * (newLevel - 1) * 450;
        player.setRequiredXP(newXP);

        player.setAttackPower(player.getAttackPower() + 3);
        player.setDefensePoints(player.getDefensePoints() + 3);
        player.setHitPoints(player.getHitPoints() + 3);

        generateMap();
    }


    public static int calcRewardXP(Villain villain) {
        int heroLevel = player.getLevel();
        int villainPower = villain.getPower();

        int xpNext = (heroLevel + 1) * 1000 + heroLevel * heroLevel * 450;
        int xpCurrent = heroLevel * 1000 + (heroLevel - 1) * (heroLevel - 1) * 450;
        int xpGap = xpNext - xpCurrent;

        // ~(level + 1) fights to level up
        double baseXP = xpGap / (double) (heroLevel + 1);

        double difficultyFactor = Math.min(1.5, villainPower / (heroLevel * 3.5));

        double xp = baseXP * difficultyFactor * (0.9 + randomGen.nextDouble() * 0.2);

        return (int) Math.max(20, xp);
    }

    public static void setCurrentView(View currentView) {
        GamePanel.currentView = currentView;
    }

    public static GameState getCurrentGameState() {
        return currentGameState;
    }

    public static void setCurrentGameState(GameState newGameState) {
        currentGameState = newGameState;
    }

    public static Map getCurrentMap() {
        return currentMap;
    }

    public static Player getPlayer() {
        return player;
    }

    public static void setPlayer(Player newPlayer) {
        player = newPlayer;
    }
}
