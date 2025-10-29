package com.warsaw42.swingy.ui.menu;

import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.view.GuiView;

import java.awt.*;

public class GameOverMenu extends AbstractMenu {

    private static final Font msgFont = new Font("Serif", Font.BOLD | Font.ITALIC, 32);
    private static final Color WIN_COLOR = new Color(255, 215, 0);
    private static final Color LOSE_COLOR = new Color(200, 50, 50);
    private static final Color CREDITS_COLOR = new Color(180, 180, 200);

    private final int panelWidth;
    private final int panelHeight;
    GamePanel.GameState state;

    private final String[] menuOptions = {"Return to Main Menu"};

    public GameOverMenu(GuiView pViewRef, GuiView.menuID pMenuID) {
        super(pViewRef, pMenuID);
        panelWidth = viewRef.getScreenWidth();
        panelHeight = viewRef.getScreenHeight();
        state = GamePanel.getCurrentGameState();
    }

    @Override
    protected void drawMenuComponents(Graphics2D g2) {
        String msgOne;
        String msgTwo;
        String creditStr;
        Player player = GamePanel.getPlayer();

        if (state == GamePanel.GameState.GAME_WON) {
            msgOne = "After years of journey " + player.getName() + " has finally reached his new home.....";
            msgTwo = "Congratulations! You have completed the game.";
        } else {
            msgOne = "Unfortunately, " + player.getName() + " has fallen into the void of eternity....";
            msgTwo = "GAME OVER";
        }
        creditStr = "Credits: https://github.com/bobbyskywalker";

        g2.setFont(msgFont);
        FontMetrics titleFm = g2.getFontMetrics();
        int titleWidth = titleFm.stringWidth(msgTwo);
        int titleX = (panelWidth - titleWidth) / 2;
        int titleY = panelHeight / 4;

        g2.setColor(TITLE_COLOR);
        g2.drawString(msgTwo, titleX + 3, titleY + 3);

        if (state == GamePanel.GameState.GAME_WON) {
            g2.setColor(WIN_COLOR);
        } else {
            g2.setColor(LOSE_COLOR);
        }
        g2.drawString(msgTwo, titleX, titleY);

        g2.setFont(buttonFont);
        FontMetrics msgFm = g2.getFontMetrics();
        int msgWidth = msgFm.stringWidth(msgOne);
        int msgX = (panelWidth - msgWidth) / 2;
        int msgY = panelHeight / 2;

        g2.setColor(TITLE_COLOR);
        g2.drawString(msgOne, msgX + 2, msgY + 2);

        g2.setColor(Color.WHITE);
        g2.drawString(msgOne, msgX, msgY);

        g2.setFont(signatureFont);
        FontMetrics creditFm = g2.getFontMetrics();
        int creditWidth = creditFm.stringWidth(creditStr);
        int creditX = (panelWidth - creditWidth) / 2;
        int creditY = (panelHeight / 20) * 18;

        g2.setColor(TITLE_COLOR);
        g2.drawString(creditStr, creditX + 2, creditY + 2);

        g2.setColor(CREDITS_COLOR);
        g2.drawString(creditStr, creditX, creditY);

        drawButton(g2);
    }

    private void drawButton(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();

        int buttonWidth = 250;
        int buttonHeight = 50;
        int buttonX = (panelWidth - buttonWidth) / 2;
        int buttonY = (panelHeight / 4) * 3;

        drawMenuButton(g2, fm, menuOptions[0], 0, buttonX, buttonY, buttonWidth, buttonHeight);
    }

    @Override
    public String[] getMenuOptions() {
        return menuOptions;
    }
}
