package com.warsaw42.swingy.panel;

import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.view.View;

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

    private static void runMenu() {
        currentView.drawMenu();
    }

    private static void runHeroCreation() {
        currentView.runHeroCreation();
    }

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

                default:
                    break;
            }
        }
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
