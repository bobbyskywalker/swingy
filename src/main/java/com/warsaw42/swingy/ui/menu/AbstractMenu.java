package com.warsaw42.swingy.ui.menu;

import com.warsaw42.swingy.controller.MenuController;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.view.GuiView;

import javax.swing.*;
import java.awt.*;

/**
 * The type Abstract menu.
 * Serves as an interface for drawing and accessing menu-specific contents.
 * Is utilized by all the UI components in the GUI view.
 */
public abstract class AbstractMenu extends JPanel {
    protected final GuiView.menuID menuId;
    protected static final Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 64);
    protected static final Font signatureFont = new Font("Serif", Font.BOLD | Font.ITALIC, 10);
    protected static final Font buttonFont = new Font("SansSerif", Font.ITALIC | Font.PLAIN, 20);
    protected static final Color BACKGROUND_COLOR = new Color(29, 51, 79);
    protected static final Color TITLE_COLOR = new Color(0, 0, 0, 100);
    protected int selectedOption = 0;
    protected transient GuiView viewRef = null; // NOTE: to be assigned in the constructor

    protected AbstractMenu(GuiView pViewRef, GuiView.menuID pMenuID) {
        viewRef = pViewRef;
        this.menuId = pMenuID;
        setPreferredSize(new Dimension(viewRef.getScreenWidth(), viewRef.getScreenHeight()));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
        addKeyListener(new MenuController(this));
    }

    public void updateGameState(final GamePanel.GameState newState) {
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

    protected abstract void drawMenuComponents(Graphics2D g2);

    protected void drawMenuButton(
            Graphics2D g2,
            FontMetrics fm,
            String option,
            final int i, final int buttonX, final int buttonY, final int buttonWidth, final int buttonHeight)
    {
        drawButtonBackgrounds(g2, i, buttonX, buttonY, buttonWidth, buttonHeight);

        g2.setColor(i == selectedOption ? Color.WHITE : new Color(200, 200, 200));

        int textX = buttonX + (buttonWidth - fm.stringWidth(option)) / 2;
        int textY = buttonY + ((buttonHeight - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(option, textX, textY);
    }

    protected void drawButtonBackgrounds(Graphics2D g2, int i, int buttonX, int buttonY, int buttonWidth, int buttonHeight) {
        if (i == selectedOption) {
            g2.setColor(new Color(16, 147, 87, 255));
            g2.fillRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);
            g2.setColor(new Color(100, 255, 185));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);

        } else {
            g2.setColor(new Color(70, 70, 100, 100));
            g2.fillRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);
            g2.setColor(new Color(150, 150, 150));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);
        }
    }

    /* SECTION: Accessors */
    public void setSelectedOption(int newOption) {
        selectedOption = newOption;
    }

    public int getSelectedOption() {
        return (selectedOption);
    }

    public GuiView.menuID getMenuId() {
        return menuId;
    }

    public abstract String[] getMenuOptions();
}
