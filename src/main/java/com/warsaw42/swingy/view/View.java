package com.warsaw42.swingy.view;

import com.warsaw42.swingy.map.Map;

public interface View {
    Map map = null;
    void drawMenu();
    void renderMap();
    void displayHUD();
    void update();
    void updateMap();
    void updateHUD();
    void displayMessages();
    void updateMessages();
    void updateGameStateOffInput(String newState); // Note: to be called by the controller
}
