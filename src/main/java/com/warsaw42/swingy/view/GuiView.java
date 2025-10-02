package com.warsaw42.swingy.view;

import com.warsaw42.swingy.controller.GamePanel;
import com.warsaw42.swingy.menu.MainMenu;

import javax.swing.*;
import java.awt.*;

public class GuiView implements View {

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    JFrame window = new JFrame();
    MainMenu menu = new MainMenu(window, this);

    public GuiView() {
        initUI();
    }

    private void initUI() {
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("swingy");

        window.setContentPane(menu);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    @Override
    public void drawMenu() {
        menu.repaint();
    }

    @Override
    public void runHeroCreation() {

    }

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
