package com.warsaw42.swingy.ui.play;

import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.ui.menu.AbstractMenu;
import com.warsaw42.swingy.view.GuiView;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.entity.coordinates.Coordinates;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class PlayWindow extends AbstractMenu {
    private final transient Player player;

    private final JTextArea inputBox = new JTextArea(10, 10);
    private final JScrollPane scrollBox = new JScrollPane(inputBox);

    private int lastInputPosition = 0;

    // fonts
    private static final String SERIF_ID = "Serif";
    private static final String SANS_SERIF_ID = "SansSerif";
    private static final Font MAP_FONT = new Font(SERIF_ID, Font.BOLD, 18);
    private static final Font MAP_SIZE_FONT = new Font(SERIF_ID, Font.ITALIC, 12);
    private static final Font HERO_STATS_TITLE_FONT = new Font(SERIF_ID, Font.BOLD, 20);
    private static final Font PLAYER_NAME_FONT = new Font(SERIF_ID, Font.BOLD | Font.ITALIC, 16);
    private static final Font ARCHETYPE_FONT = new Font(SERIF_ID, Font.ITALIC, 14);
    private static final Font LVL_FONT = new Font(SANS_SERIF_ID, Font.BOLD, 14);
    private static final Font XP_FONT = new Font(SANS_SERIF_ID, Font.PLAIN, 12);
    private static final Font STAT_FONT = new Font(SANS_SERIF_ID, Font.BOLD, 13);
    private static final Font POS_FONT = new Font(SANS_SERIF_ID, Font.ITALIC, 11);
    private static final Font INPUT_FONT = new Font("Monospaced", Font.PLAIN, 12);

    // map colors
    private static final Color MAP_BORDER_CELL_COLOR = new Color(139, 69, 19, 180);
    private static final Color MAP_PLAYER_CELL_COLOR = new Color(60, 120, 60, 100);
    private static final Color MAP_EMPTY_CELL_COLOR = new Color(34, 49, 34, 120);
    private static final Color MAP_BORDER_STROKE_COLOR = new Color(101, 67, 33, 255);
    private static final Color MAP_CELL_STROKE_COLOR = new Color(50, 50, 50, 100);
    private static final Color MAP_TITLE_COLOR = new Color(218, 165, 32);
    private static final Color MAP_SIZE_COLOR = new Color(169, 169, 169);

    // stats colors
    private static final Color STATS_PANEL_BG_COLOR = new Color(20, 20, 30, 200);
    private static final Color STATS_PANEL_BORDER_COLOR = new Color(218, 165, 32, 180);
    private static final Color STATS_TITLE_COLOR = new Color(218, 165, 32);
    private static final Color STATS_PLAYER_NAME_COLOR = new Color(230, 230, 250);
    private static final Color STATS_ARCHETYPE_COLOR = new Color(186, 85, 211);
    private static final Color STATS_LEVEL_COLOR = new Color(255, 215, 0);
    private static final Color STATS_XP_COLOR = new Color(144, 238, 144);
    private static final Color STATS_ATTACK_COLOR = new Color(255, 99, 71);
    private static final Color STATS_DEFENSE_COLOR = new Color(135, 206, 250);
    private static final Color STATS_HP_COLOR = new Color(50, 205, 50);
    private static final Color STATS_POSITION_COLOR = new Color(169, 169, 169);

    // input box colors
    private static final Color INPUT_BG_COLOR = new Color(25, 15, 35, 220);
    private static final Color INPUT_FG_COLOR = new Color(180, 255, 180);
    private static final Color CARET_COLOR = new Color(255, 215, 0);

    public PlayWindow(GuiView pViewRef, GuiView.menuID pMenuID, Player pPlayer) {
        super(pViewRef, pMenuID);
        player = pPlayer;

        setLayout(null);
        inputBox.setEditable(true);
        inputBox.setLineWrap(true);
        inputBox.setWrapStyleWord(true);
        this.add(scrollBox);

        inputBox.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int keycode = e.getKeyCode();
                boolean isLetter = (keycode >= KeyEvent.VK_A && keycode <= KeyEvent.VK_Z);
                if (!isLetter) {
                    e.consume();
                    for (KeyListener listener : PlayWindow.this.getKeyListeners()) {
                        listener.keyPressed(e);
                    }
                }
            }
        });

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                inputBox.requestFocusInWindow();
            }
        });
    }

    private BufferedImage loadArchetypeImage() {
        try {
            Player.Archetype archetype = player.getClassType();
            return switch (archetype) {
                case ROGUE -> ImageIO.read(
                        Objects.requireNonNull(getClass().getResourceAsStream(
                                "/archetypes/rogue.png")));
                case KNIGHT -> ImageIO.read(
                        Objects.requireNonNull(getClass().getResourceAsStream(
                                "/archetypes/knight.png")));
                case NECROMANCER -> ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(
                        "/archetypes/necromancer.png")));
            };
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("java:S3776")
    private void drawMap(Graphics2D g2) {
        Map currentMap = GamePanel.getCurrentMap();

        int mapAreaWidth = getWidth() / 2;
        int mapAreaHeight = getHeight() / 2;
        int mapPadding = 20;

        int mapSize = currentMap.getSize();
        int availableWidth = mapAreaWidth - (mapPadding * 2);
        int availableHeight = mapAreaHeight - (mapPadding * 2);

        int cellSize = Math.min(availableWidth / mapSize, availableHeight / mapSize);

        int gridWidth = cellSize * mapSize;
        int gridHeight = cellSize * mapSize;
        int startX = mapPadding + (availableWidth - gridWidth) / 2;
        int startY = mapPadding + (availableHeight - gridHeight) / 2;

        Coordinates playerPos = player.getCoordinates();
        int playerX = playerPos.getX();
        int playerY = playerPos.getY();

        BufferedImage playerSprite = loadArchetypeImage();

        for (int y = 0; y < mapSize; y++) {
            for (int x = 0; x < mapSize; x++) {
                int cellX = startX + (x * cellSize);
                int cellY = startY + (y * cellSize);

                boolean isPlayer = (playerX == x && playerY == y);
                @SuppressWarnings("java:S2589") /* sonar false positive */
                boolean isBorder = (x == 0 || y == 0 || x == mapSize - 1 || y == mapSize - 1);

                if (isBorder) {
                    g2.setColor(MAP_BORDER_CELL_COLOR);
                } else if (isPlayer) {
                    g2.setColor(MAP_PLAYER_CELL_COLOR);
                } else {
                    g2.setColor(MAP_EMPTY_CELL_COLOR);
                }

                g2.fillRect(cellX, cellY, cellSize, cellSize);

                if (isPlayer && playerSprite != null) {
                    int spritePadding = 2;
                    int spriteSize = cellSize - (spritePadding * 2);
                    g2.drawImage(playerSprite,
                            cellX + spritePadding,
                            cellY + spritePadding,
                            spriteSize,
                            spriteSize,
                            this);
                }

                if (isBorder) {
                    g2.setColor(MAP_BORDER_STROKE_COLOR);
                    g2.setStroke(new BasicStroke(2));
                } else {
                    g2.setColor(MAP_CELL_STROKE_COLOR);
                    g2.setStroke(new BasicStroke(1));
                }
                g2.drawRect(cellX, cellY, cellSize, cellSize);
            }
        }

        g2.setColor(MAP_TITLE_COLOR);
        g2.setFont(MAP_FONT);
        g2.drawString("⚔ Realm Map ⚔", mapPadding, mapPadding - 5);

        g2.setFont(MAP_SIZE_FONT);
        g2.setColor(MAP_SIZE_COLOR);
        g2.drawString("Size: " + mapSize + "x" + mapSize, mapPadding, getHeight() / 2 - 5);
    }

    private void drawPlayerStats(Graphics2D g2) {
        final int statsX = getWidth() - 280;
        int statsY = 50;
        int lineHeight = 28;

        // bg
        g2.setColor(STATS_PANEL_BG_COLOR);
        g2.fillRoundRect(statsX - 15, statsY - 25, 270, 250, 15, 15);
        g2.setColor(STATS_PANEL_BORDER_COLOR);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(statsX - 15, statsY - 25, 270, 250, 15, 15);

        // title
        g2.setFont(HERO_STATS_TITLE_FONT);
        g2.setColor(STATS_TITLE_COLOR);
        g2.drawString("⚔ Hero Stats ⚔", statsX, statsY);
        statsY += lineHeight + 10;

        // name and class
        g2.setFont(PLAYER_NAME_FONT);
        g2.setColor(STATS_PLAYER_NAME_COLOR);
        g2.drawString(player.getName(), statsX, statsY);
        statsY += lineHeight - 5;

        g2.setFont(ARCHETYPE_FONT);
        g2.setColor(STATS_ARCHETYPE_COLOR);
        g2.drawString("the " + player.getClassType(), statsX, statsY);
        statsY += lineHeight + 5;

        // lvl and xp
        g2.setFont(LVL_FONT);
        g2.setColor(STATS_LEVEL_COLOR);
        g2.drawString("Level " + player.getLevel(), statsX, statsY);
        statsY += lineHeight - 5;

        g2.setFont(XP_FONT);
        g2.setColor(STATS_XP_COLOR);
        g2.drawString("XP: " + player.getCurrentXP() + " / " + player.getRequiredXP(), statsX, statsY);
        statsY += lineHeight + 5;

        // stats
        g2.setFont(STAT_FONT);

        g2.setColor(STATS_ATTACK_COLOR);
        String weaponIcon = player.isWeaponEquipped() ? " ⚔" : "";
        g2.drawString("⚔ Attack: " + player.getAttackPower() + weaponIcon, statsX, statsY);
        statsY += lineHeight;

        g2.setColor(STATS_DEFENSE_COLOR);
        String armorIcon = player.isArmorEquipped() ? " 🛡" : "";
        g2.drawString("🛡 Defense: " + player.getDefensePoints() + armorIcon, statsX, statsY);
        statsY += lineHeight;

        g2.setColor(STATS_HP_COLOR);
        String helmIcon = player.isHelmEquipped() ? " ⛨" : "";
        g2.drawString("❤ HP: " + player.getHitPoints() + helmIcon, statsX, statsY);
        statsY += lineHeight + 5;

        // pos
        Coordinates coords = player.getCoordinates();
        g2.setFont(POS_FONT);
        g2.setColor(STATS_POSITION_COLOR);
        g2.drawString("Position: (" + coords.getX() + ", " + coords.getY() + ")", statsX, statsY);
    }

    private void drawInputBox() {
        int inputX = getWidth() / 4;
        int inputY = getHeight() / 2 + 20;
        int inputWidth = getWidth() / 2;
        int inputHeight = getHeight() / 2 - 40;

        scrollBox.setBounds(inputX, inputY, inputWidth, inputHeight);
        inputBox.setBackground(INPUT_BG_COLOR);
        inputBox.setForeground(INPUT_FG_COLOR);
        inputBox.setCaretColor(CARET_COLOR);
        inputBox.setFont(INPUT_FONT);
        scrollBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 165, 32), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        inputBox.requestFocusInWindow();

        if (inputBox.getText().isEmpty()) {
            inputBox.append("> ");
            lastInputPosition = inputBox.getText().length();
        }
    }

    protected void drawMenuComponents(Graphics2D g2) {
        drawMap(g2);
        drawPlayerStats(g2);
        drawInputBox();
    }

    public String[] getMenuOptions() {
        return new String[0];
    }

    public JTextArea getInputBox() {
        return inputBox;
    }

    public int getLastInputPosition() {
        return lastInputPosition;
    }

    public void setLastInputPosition(int pos) {
        this.lastInputPosition = pos;
    }
}