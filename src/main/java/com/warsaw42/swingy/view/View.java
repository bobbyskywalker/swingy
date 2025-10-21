package com.warsaw42.swingy.view;

import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.player.Player;

public interface View {
    Map map = null;
    void drawMenu();
    void runHeroCreation();
    void runHeroLoading();
    void runGame(Player player, Map currentMap);
    void runGameWon(Player player) throws InterruptedException;
    void runGameOver(Player player) throws InterruptedException;
    void updateGameStateOffInput(GamePanel.GameState newState); // Note: to be called by the controller
}
