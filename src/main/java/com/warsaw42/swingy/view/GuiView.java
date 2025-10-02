package com.warsaw42.swingy.view;

import javax.swing.*;

public class GuiView implements View {

    JFrame window = new JFrame();

    public GuiView() {
        initUI();
    }

    private void initUI() {
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("swingy");
        window.setSize(800, 600);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    @Override
    public void drawMenu() {

    }

    @Override
    public void updateMenu() {

    }

    @Override
    public void renderMap() {

    }

    @Override
    public void displayHUD() {

    }

    @Override
    public void update() {

    }

    @Override
    public void updateMap() {

    }

    @Override
    public void updateHUD() {

    }

    @Override
    public void displayMessages() {

    }

    @Override
    public void updateMessages() {

    }

    @Override
    public void getInput() {

    }
}
