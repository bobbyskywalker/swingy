package com.warsaw42.swingy.view;

import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.ui.menu.AbstractMenu;
import com.warsaw42.swingy.ui.menu.HeroCreationMenu;
import com.warsaw42.swingy.ui.menu.MainMenu;

import javax.swing.*;
import java.awt.*;

public class GuiView implements View {
    public enum menuID {
        MAIN_MENU,
        HERO_CREATION_MENU
    }

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    JFrame window = new JFrame();
    JPanel cards = new JPanel(new CardLayout());
    AbstractMenu mainMenu = new MainMenu(this, menuID.MAIN_MENU);
    AbstractMenu heroCreationMenu = new HeroCreationMenu(this, menuID.HERO_CREATION_MENU);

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
        ((CardLayout) cards.getLayout()).show(cards, "MENU");
        mainMenu.requestFocusInWindow();
    }

    @Override
    public void runHeroCreation() {
        ((CardLayout) cards.getLayout()).show(cards, "HERO_CREATION_MENU");
        heroCreationMenu.requestFocusInWindow();
        heroCreationMenu.repaint();
    }

    @Override
    public void runGame(Player player, Map currentMap) {}

    @Override
    public void renderMap() { }

    @Override
    public void displayHUD() { }

    @Override
    public void update() { }

    @Override
    public void updateMap() { }

    @Override
    public void updateHUD() { }

    @Override
    public void displayMessages() { }

    @Override
    public void updateMessages() { }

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
