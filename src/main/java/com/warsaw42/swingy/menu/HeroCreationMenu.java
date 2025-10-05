package com.warsaw42.swingy.menu;

import com.warsaw42.swingy.view.GuiView;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class HeroCreationMenu extends AbstractMenu {
    private final int panelWidth;
    private final int panelHeight;
    private static final int SCALED_WIDTH = 128;
    private static final int SCALED_HEIGHT = 128;
    private static final int BUTTON_WIDTH = 122;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 50;
    private static final int SPRITE_SPACING = 40;
    private static final String[] menuOptions = {"Knight", "Rogue", "Necromancer"};
    private static final int NUM_SPRITES = menuOptions.length;
    private static final int TOTAL_ROW_WIDTH = (NUM_SPRITES * SCALED_WIDTH) + ((NUM_SPRITES - 1) * SPRITE_SPACING);

    private final int descriptionY;
    private static final String KNIGHT_DESCRIPTION = "Balanced fighter, excels in defense.";
    private static final String ROGUE_DESCRIPTION = "Fast and cunning, high damage but fragile.";
    private static final String NECROMANCER_DESCRIPTION = "Master of dark arts, lower defense, high HP.";

    private transient BufferedImage necromancerSprite;
    private transient BufferedImage rogueSprite;
    private transient BufferedImage knightSprite;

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

    public HeroCreationMenu(GuiView pViewRef, GuiView.menuID pMenuID) {
        super(pViewRef, pMenuID);
        panelWidth = viewRef.getScreenWidth();
        panelHeight = viewRef.getScreenHeight();
        descriptionY = panelHeight / 3 * 2;
        try {
            loadArchetypeImages();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void drawMenuComponents(Graphics2D g2) {
        drawClassSelect(g2);
        drawNameInputBox();
        drawClassDescriptions(g2);
    }

    private void drawClassDescriptions(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();
        String description;
        String stats;

        switch (selectedOption) {
            case 0:
                description = KNIGHT_DESCRIPTION;
                stats = "Attack: 3, Defense: 5, Hit Points: 4";
                break;
            case 1:
                description = ROGUE_DESCRIPTION;
                stats = "Attack: 5, Defense: 2, HP: 3";
                break;
            case 2:
                description = NECROMANCER_DESCRIPTION;
                stats = "Attack: 4, Defense: 2, HP: 5";
                break;
            default:
                return;
        }

        int centeredX = (panelWidth - fm.stringWidth(description)) / 2;
        g2.drawString(description, centeredX, descriptionY);

        int statsX = (panelWidth - fm.stringWidth(stats)) / 2;
        int statsY = descriptionY + fm.getHeight() + 10;
        g2.drawString(stats, statsX, statsY);
    }

    private void drawClassImages(Graphics2D g2) {
        int startX = (panelWidth - TOTAL_ROW_WIDTH) / 2;
        int y = panelHeight / 6;

        g2.drawImage(knightSprite, startX, y, SCALED_WIDTH, SCALED_HEIGHT, this);
        g2.drawImage(rogueSprite, startX + (SCALED_WIDTH + SPRITE_SPACING), y, SCALED_WIDTH, SCALED_HEIGHT, this);
        g2.drawImage(necromancerSprite, startX + 2 * (SCALED_WIDTH + SPRITE_SPACING), y, SCALED_WIDTH, SCALED_HEIGHT, this);
    }

    private void drawClassButtons(Graphics2D g2) {
        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();

        int startX = (panelWidth - TOTAL_ROW_WIDTH) / 2;

        for (int i = 0; i < menuOptions.length; i++) {
            String option = menuOptions[i];
            int buttonX = startX + i * (BUTTON_WIDTH + BUTTON_SPACING);
            int buttonY = (getHeight() - BUTTON_HEIGHT) / 2;

            drawMenuButton(g2, fm, option, i, buttonX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        }
    }

    private void drawClassSelect(Graphics2D g2) {
        drawClassImages(g2);
        drawClassButtons(g2);
    }

    private void drawNameInputBox() {}

    /* SECTION: Accessors */
    public String[] getMenuOptions() {
        return menuOptions;
    }

}
