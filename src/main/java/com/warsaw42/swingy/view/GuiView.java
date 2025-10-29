package com.warsaw42.swingy.view;

import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.ui.menu.*;
import com.warsaw42.swingy.ui.play.PlayWindow;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GuiView implements View {
    public enum menuID {
        MAIN_MENU,
        HERO_CREATION_MENU,
        HERO_SELECTION_MENU,
        PLAY_WINDOW,
        GAME_OVER_MENU
    }

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    JFrame window = new JFrame();
    JPanel cards = new JPanel(new CardLayout());
    AbstractMenu mainMenu = new MainMenu(this, menuID.MAIN_MENU);
    AbstractMenu heroCreationMenu = new HeroCreationMenu(this, menuID.HERO_CREATION_MENU);
    AbstractMenu heroSelectionMenu = null;
    PlayWindow playWindow = null;
    GameOverMenu gameOverMenu = null;

    public GuiView() {
        initUI();
    }

    private void initUI() {
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("swingy");

        cards.add(mainMenu, "MAIN_MENU");
        cards.add(heroCreationMenu, "HERO_CREATION_MENU");

        window.setContentPane(cards);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    @Override
    public void drawMenu() {
        cleanupGamePanels();
        ((CardLayout) cards.getLayout()).show(cards, "MAIN_MENU");
        mainMenu.requestFocusInWindow();
    }

    @Override
    public void runHeroCreation() {
        ((CardLayout) cards.getLayout()).show(cards, "HERO_CREATION_MENU");
        heroCreationMenu.requestFocusInWindow();
    }

    @Override
    public void runHeroLoading(List<HeroDisplayRecord> heroList) {
        if (heroSelectionMenu == null) {
            heroSelectionMenu = new HeroSelectionMenu(this, menuID.HERO_SELECTION_MENU, heroList);
            cards.add(heroSelectionMenu, "HERO_SELECTION_MENU");
            ((CardLayout) cards.getLayout()).show(cards, "HERO_SELECTION_MENU");
            heroSelectionMenu.requestFocusInWindow();
        }
    }

    @Override
    public void runGame(Player player, Map currentMap) {
        if (playWindow == null) {
            playWindow = new PlayWindow(this, menuID.PLAY_WINDOW, GamePanel.getPlayer());
            cards.add(playWindow, "PLAY_WINDOW");
            ((CardLayout) cards.getLayout()).show(cards, "PLAY_WINDOW");
            playWindow.requestFocusInWindow();
        }
    }

    @Override
    public void runGameWon(Player player) {
        if (gameOverMenu == null) {
            gameOverMenu = new GameOverMenu(this, menuID.GAME_OVER_MENU);
            cards.add(gameOverMenu, "GAME_WON");
        }
        ((CardLayout) cards.getLayout()).show(cards, "GAME_WON");
        gameOverMenu.requestFocusInWindow();
    }

    @Override
    public void runGameOver(Player player) {
        if (gameOverMenu == null) {
            gameOverMenu = new GameOverMenu(this, menuID.GAME_OVER_MENU);
            cards.add(gameOverMenu, "GAME_OVER");
        }
        ((CardLayout) cards.getLayout()).show(cards, "GAME_OVER");
        gameOverMenu.requestFocusInWindow();
    }

    private void cleanupGamePanels() {
        if (heroSelectionMenu != null) {
            cards.remove(heroSelectionMenu);
            heroSelectionMenu = null;
        }
        if (playWindow != null) {
            cards.remove(playWindow);
            playWindow = null;
        }
        if (gameOverMenu != null) {
            cards.remove(gameOverMenu);
            gameOverMenu = null;
        }
    }

    @Override
    public void dispose() {
        cleanupGamePanels();
        window.dispose();
    }

    @Override
    public void updateGameStateOffInput(GamePanel.GameState newState) {
        GamePanel.setCurrentGameState(newState);
    }

    public int getScreenWidth() {
        return SCREEN_WIDTH;
    }

    public int getScreenHeight() {
        return SCREEN_HEIGHT;
    }
}