package com.warsaw42.swingy.view;

import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.entity.player.Player;

import java.util.List;

public interface View {
    Map map = null;
    void drawMenu();
    void runHeroCreation();
    void runHeroLoading(List<HeroDisplayRecord> heroList);
    void runGame(Player player, Map currentMap);
    void runGameWon(Player player) throws InterruptedException;
    void runGameOver(Player player) throws InterruptedException;
    void updateGameStateOffInput(GamePanel.GameState newState); // Note: to be called by the controller
    void dispose();
}
