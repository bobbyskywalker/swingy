package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.view.View;

public class GamePanel {
    private static final String[] gameStates = {"MENU", "GAMEPLAY", "GAME_OVER"};
    private static String currentGameState = gameStates[0];
    private static View currentView;
    private static Player player;

    public static void runMenu() {
        currentView.updateMenu();
        currentView.drawMenu();
    }

    public static void setCurrentView(View currentView) {
        GamePanel.currentView = currentView;
    }
}
