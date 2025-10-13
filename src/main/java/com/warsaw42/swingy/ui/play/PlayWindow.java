package com.warsaw42.swingy.ui.play;

import com.warsaw42.swingy.ui.menu.AbstractMenu;
import com.warsaw42.swingy.view.GuiView;

import javax.swing.*;
import java.awt.*;

public class PlayWindow extends AbstractMenu {

    public PlayWindow(GuiView pViewRef, GuiView.menuID pMenuID) {
        super(pViewRef, pMenuID);
    }

    private void drawMap() {}

    private void drawPlayerStats() {}

    private void drawInputBox() {}

    protected void drawMenuComponents(Graphics2D g2) {

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Paint oldPaint = g2.getPaint();
            GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(20, 30, 60),
                    0, getHeight(), BACKGROUND_COLOR);
            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setPaint(oldPaint);
            drawMenuComponents(g2);
        } finally {
            g2.dispose();
        }
    }

    public String[] getMenuOptions() {
        return new String[0];
    }
}
