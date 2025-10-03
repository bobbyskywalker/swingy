package com.warsaw42.swingy.menu;

import com.warsaw42.swingy.controller.GamePanel;
import com.warsaw42.swingy.view.GuiView;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class HeroCreationMenu extends JPanel {
    private final transient GuiView viewRef;

    /* SECTION: fonts */
    Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 64);
    Font buttonFont = new Font("SansSerif", Font.ITALIC | Font.PLAIN, 20);

    /* SECTION: Constants */
    private static final Color BACKGROUND_COLOR = new Color(29, 51, 79);
    private final int panelWidth;
    private final int panelHeight;
    private static final int SCALED_WIDTH = 128;
    private static final int SCALED_HEIGHT = 128;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_WIDTH = 122;
    private static final int BUTTON_SPACING = 50;
    private static final int SPRITE_SPACING = 40;
    private static final String[] menuOptions = {"Knight", "Rogue", "Necromancer"};
    private static final int NUM_SPRITES = menuOptions.length;
    private static final int TOTAL_ROW_WIDTH = (NUM_SPRITES * SCALED_WIDTH) + ((NUM_SPRITES - 1) * SPRITE_SPACING);
    private transient BufferedImage necromancerSprite;
    private transient BufferedImage rogueSprite;
    private transient BufferedImage knightSprite;

    /* SECTION: dynamic elements */
    private int selectedOption = 0;

    private void loadArchetypeImages() throws IOException {
        necromancerSprite = ImageIO.read(
                Objects.requireNonNull(getClass().getResourceAsStream(
                        "/archetypes/necromancer.png")));
        rogueSprite = ImageIO.read(
                Objects.requireNonNull(getClass().getResourceAsStream(
                        "/archetypes/rogue.png")));
        knightSprite = ImageIO.read(
                Objects.requireNonNull(getClass().getResourceAsStream(
                        "/archetypes/knight.png")));
    }

    public HeroCreationMenu(GuiView pViewRef) {
        viewRef = pViewRef;
        panelWidth = viewRef.getScreenWidth();
        panelHeight = viewRef.getScreenHeight();
        try {
            loadArchetypeImages();
        } catch (IOException e) {
            e.printStackTrace();
        }
        setPreferredSize(new Dimension(viewRef.getScreenWidth(), viewRef.getScreenHeight()));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
        addKeyListener(new HeroCreationController(this));
    }

    void updateGameState(final GamePanel.GameState newState) {
        viewRef.updateGameStateOffInput(newState);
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
            drawClassSelect(g2);
            drawNameInputBox();
        } finally {
            g2.dispose();
        }
    }

    private void drawClassImages(Graphics2D g2) {
        int startX = (panelWidth - TOTAL_ROW_WIDTH) / 2;
        int y = panelHeight / 6;

        g2.drawImage(knightSprite, startX, y, SCALED_WIDTH, SCALED_HEIGHT, this);
        g2.drawImage(rogueSprite, startX + (SCALED_WIDTH + SPRITE_SPACING), y, SCALED_WIDTH, SCALED_HEIGHT, this);
        g2.drawImage(necromancerSprite, startX + 2 * (SCALED_WIDTH + SPRITE_SPACING), y, SCALED_WIDTH, SCALED_HEIGHT, this);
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

    private void drawClassButtons(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();

        int startX = (panelWidth - TOTAL_ROW_WIDTH) / 2;

        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            int buttonX = startX + i * (BUTTON_WIDTH + BUTTON_SPACING);
            int buttonY = (getHeight() - BUTTON_HEIGHT) / 2;

            drawButtonBackgrounds(g2, i, buttonX, buttonY);

            g2.setColor(i == selectedOption ? Color.WHITE : new Color(200, 200, 200));

            int textX = buttonX + (BUTTON_WIDTH - fm.stringWidth(option)) / 2;
            int textY = buttonY + ((BUTTON_HEIGHT - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(option, textX, textY);
        }
    }

    private void drawClassSelect(Graphics2D g2) {
        drawClassImages(g2);
        drawClassButtons(g2);
    }

    private void drawNameInputBox() {}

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
