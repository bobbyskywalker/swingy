package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.view.View;

public class GamePanel {
    private static final String[] gameStates = {"MENU", "HERO_CREATION", "HERO_SELECTION", "GAMEPLAY", "GAME_OVER"};
    private static boolean running = true;
    private static String currentGameState = gameStates[0];
    private static View currentView;
    private static Player player;

    public static void runMenu() {
        currentView.updateMenu();
        currentView.drawMenu();
        currentView.getInput();
    }

    public static void handleGameState() {
        while (running) {
            switch (currentGameState) {
                case "MENU":
                    runMenu();
                    break;
                default:
                    break;
            }
        }
    }

    public static void setCurrentView(View currentView) {
        GamePanel.currentView = currentView;
    }

    public static String getCurrentGameState() {
        return currentGameState;
    }

    public static void setCurrentGameState(String newGameState) {
        currentGameState = newGameState;
    }
}
