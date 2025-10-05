package com.warsaw42.swingy.ui.menu;

import com.warsaw42.swingy.view.GuiView;

import java.awt.*;

public class MainMenu extends AbstractMenu {
    private static final int BUTTON_WIDTH = 250;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 20;
    private final String[] menuOptions = {"New Hero", "Load Hero", "Quit"};
    private static final String SIGNATURE_ONE = "Created by agarbacz";
    private static final String SIGNATURE_TWO = "42 Warsaw 2025";

    public MainMenu(GuiView pViewRef, GuiView.menuID pMenuID) {
        super(pViewRef, pMenuID);
    }

    /* SECTION: Drawing */
    protected void drawMenuComponents(Graphics2D g2) {
        drawTitle(g2);
        drawSignature(g2);
        drawMenu(g2);
    }

    private void drawTitle(Graphics2D g2) {
        g2.setFont(titleFont);

        String title = "Swingy";
        FontMetrics fm = g2.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        int titleX = (getWidth() - titleWidth) / 2;
        int titleY = (getHeight() / 4);

        g2.setColor(TITLE_COLOR);
        g2.drawString(title, titleX + 3, titleY + 3);

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX, titleY);
    }

    private void drawSignature(Graphics2D g2) {
        g2.setFont(signatureFont);

        FontMetrics fm = g2.getFontMetrics();
        int signatureOneWidth = fm.stringWidth(SIGNATURE_ONE);
        int signatureTwoWidth = fm.stringWidth(SIGNATURE_TWO);

        int signatureOneX = (getWidth() - signatureOneWidth) / 2;
        int signatureTwoX = (getWidth() - signatureTwoWidth) / 2;

        int signatureOneY = (getHeight() / 20) * 18;
        int signatureTwoY = (getHeight() / 20) * 19;

        // Draw shadows
        g2.setColor(TITLE_COLOR);
        g2.drawString(SIGNATURE_ONE, signatureOneX + 3, signatureOneY + 3);
        g2.drawString(SIGNATURE_TWO, signatureTwoX + 3, signatureTwoY + 3);

        // Draw text
        g2.setColor(Color.WHITE);
        g2.drawString(SIGNATURE_ONE, signatureOneX, signatureOneY);
        g2.drawString(SIGNATURE_TWO, signatureTwoX, signatureTwoY);
    }

    private void drawMenu(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();

        int startY = getHeight() / 2;

        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            int buttonX = (getWidth() - BUTTON_WIDTH) / 2;
            int buttonY = startY + i * (BUTTON_HEIGHT + BUTTON_SPACING);

            drawMenuButton(g2, fm, option, i, buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        }
    }

    /* SECTION: Accessors */
    public String[] getMenuOptions() {
        return menuOptions;
    }

}
