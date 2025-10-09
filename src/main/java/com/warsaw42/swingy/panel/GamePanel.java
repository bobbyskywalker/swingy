package com.warsaw42.swingy.panel;

import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.view.View;

import java.util.Random;

/**
 * The highest level interface for the game.
 * Serves as the MVC controller.
 * Delegates logic to the selected view.
 */
public class GamePanel {
    public enum GameState {
        MENU,
        HERO_CREATION,
        HERO_SELECTION,
        GAMEPLAY,
        GAME_OVER
    }
    private static boolean running = true;
    private static GameState currentGameState = GameState.MENU;
    private static View currentView;
    private static Player player;
    private static boolean mapInit = true;
    private static Map currentMap;

    private static Random randomGen = new Random();

    public static void generateMap() {
        int playerLevel = player.getLevel();
        int mapSize = (playerLevel - 1) * 5 + 10 - (playerLevel % 2);
        currentMap = new Map(mapSize);
        currentMap.spawnVillains(playerLevel);
    }

    private static void runMenu() {
        currentView.drawMenu();
    }

    private static void runHeroCreation() {
        currentView.runHeroCreation();
    }

    private static void runGame() {
        if (mapInit) {
            generateMap();
            mapInit = false;
        }
        currentMap.printMap(player.getCoordinates());
        currentView.runGame(player, currentMap);
    }

    /**
     * The game state handler, delegates the logic to the currently selected View instance.
     */
    public static void handleGameState() {
        while (running) {
            switch (currentGameState) {
                case MENU:
                    runMenu();
                    break;
                case HERO_CREATION:
                    runHeroCreation();
                    break;
                case HERO_SELECTION:
                    break;
                case GAMEPLAY:
                    runGame();
                    break;
                default:
                    break;
            }
        }
    }

    public static boolean simPlayerRun() {
        return randomGen.nextBoolean();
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

    public static void setPlayer(Player newPlayer) {
        player = newPlayer;
    }
}
