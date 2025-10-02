package com.warsaw42.swingy.menu;

import com.warsaw42.swingy.controller.GamePanel;
import com.warsaw42.swingy.view.GuiView;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JPanel {
    Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 64);
    Font signatureFont = new Font("Serif", Font.BOLD | Font.ITALIC, 10);
    Font buttonFont = new Font("SansSerif", Font.ITALIC | Font.PLAIN, 20);

    private static final Color BACKGROUND_COLOR = new Color(29, 51, 79);
    private static final Color TITLE_COLOR = new Color(0, 0, 0, 100);
    private static final int BUTTON_WIDTH = 250;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 20;

    private final String[] menuOptions = {"New Hero", "Load Hero", "Quit"};
    private static final String signatureOne = "Created by agarbacz";
    private static final String signatureTwo = "42 Warsaw 2025";
    private int selectedOption = 0;
    private final JFrame parentFrame;

    private final transient GuiView viewRef;

    public MainMenu(JFrame pParentFrame, GuiView pViewRef) {
        parentFrame = pParentFrame;
        viewRef = pViewRef;
        setPreferredSize(new Dimension(viewRef.getScreenWidth(), viewRef.getScreenHeight()));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
        addKeyListener(new MenuController(this));
    }

    void updateGameState(final GamePanel.GameState newState) {
        viewRef.updateGameStateOffInput(newState);
    }

    /* SECTION: Drawing */

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Paint oldPaint = g2.getPaint();
            GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(20, 30, 60),               // top color (dark navy)
                    0, getHeight(), BACKGROUND_COLOR); // bottom color (blueish)
            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setPaint(oldPaint);
            drawTitle(g2);
            drawSignature(g2);
            drawMenu(g2);
        } finally {
            g2.dispose();
        }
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
        int signatureOneWidth = fm.stringWidth(signatureOne);
        int signatureTwoWidth = fm.stringWidth(signatureTwo);

        int signatureOneX = (getWidth() - signatureOneWidth) / 2;
        int signatureTwoX = (getWidth() - signatureTwoWidth) / 2;

        int signatureOneY = (getHeight() / 20) * 18;
        int signatureTwoY = (getHeight() / 20) * 19;

        // Draw shadows
        g2.setColor(TITLE_COLOR);
        g2.drawString(signatureOne, signatureOneX + 3, signatureOneY + 3);
        g2.drawString(signatureTwo, signatureTwoX + 3, signatureTwoY + 3);

        // Draw text
        g2.setColor(Color.WHITE);
        g2.drawString(signatureOne, signatureOneX, signatureOneY);
        g2.drawString(signatureTwo, signatureTwoX, signatureTwoY);
    }


    private void drawButtonBackgrounds(Graphics2D g2, int i, int buttonX, int buttonY) {
        if (i == selectedOption) {
            g2.setColor(new Color(16, 147, 87, 255));
            g2.fillRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 15, 15);
            g2.setColor(new Color(100, 255, 185));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 15, 15);

        } else {
            g2.setColor(new Color(70, 70, 100, 100));
            g2.fillRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 15, 15);
            g2.setColor(new Color(150, 150, 150));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT, 15, 15);
        }
    }

    private void drawMenu(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();

        int startY = getHeight() / 2;

        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            int buttonX = (getWidth() - BUTTON_WIDTH) / 2;
            int buttonY = startY + i * (BUTTON_HEIGHT + BUTTON_SPACING);

            drawButtonBackgrounds(g2, i, buttonX, buttonY);

            g2.setColor(i == selectedOption ? Color.WHITE : new Color(200, 200, 200));

            int textX = buttonX + (BUTTON_WIDTH - fm.stringWidth(option)) / 2;
            int textY = buttonY + ((BUTTON_HEIGHT - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(option, textX, textY);
        }
    }

    /* SECTION: Accessors */

    public void setSelectedOption(int newOption) {
        selectedOption = newOption;
    }

    public int getSelectedOption() {
        return (selectedOption);
    }

    public String[] getMenuOptions() {
        return menuOptions;
    }

}
