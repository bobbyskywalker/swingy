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
    Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 64);
    Font buttonFont = new Font("SansSerif", Font.ITALIC | Font.PLAIN, 20);

    private static final Color BACKGROUND_COLOR = new Color(29, 51, 79);
    private static final Color TITLE_COLOR = new Color(0, 0, 0, 100);
    private static final int BUTTON_WIDTH = 250;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_SPACING = 20;
    private final String[] menuOptions = {"Rogue", "Knight", "Necromancer"};
    private int selectedOption = 0;
    private final transient GuiView viewRef;

    private BufferedImage necromancerSprite;
    private BufferedImage rogueSprite;
    private BufferedImage knightSprite;

    int scaledWidth = 128;
    int scaledHeight = 128;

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
        try {
            loadArchetypeImages();
        } catch (IOException e) {
            e.printStackTrace();
        }
        setPreferredSize(new Dimension(viewRef.getScreenWidth(), viewRef.getScreenHeight()));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
//        addKeyListener(new MenuController(this));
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

    private void drawNameInputBox() {}

    private void drawClassImages(Graphics2D g2) {
        g2.drawImage(knightSprite, viewRef.getScreenWidth()/2, viewRef.getScreenHeight()/2, scaledWidth, scaledHeight, this);
//        g2.drawImage(rogueSprite, 60, 30, null);
//        g2.drawImage(necromancerSprite, 90, 30, null);
    }

    private void drawClassSelect(Graphics2D g2) {
        drawClassImages(g2);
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
