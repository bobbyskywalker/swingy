package com.warsaw42.swingy.menu;

import com.warsaw42.swingy.view.GuiView;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JPanel {
    Font f = new Font("sans-serif", Font.PLAIN, 10);
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 200;
    private static final int BUTTON_SPACING = 200;
    private final String[] menuOptions = {"New Hero", "Load Hero", "Quit"};
    private int selectedOption = 0;
    private final JFrame parentFrame;

    private GuiView viewRef;

    public MainMenu(JFrame pParentFrame, GuiView pViewRef) {
        parentFrame = pParentFrame;
        viewRef = pViewRef;
        setPreferredSize(new Dimension(viewRef.getScreenWidth(), viewRef.getScreenHeight()));
        setBackground(new Color(20, 20, 40));
        setFocusable(true);
//        addKeyListener(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawTitle(g2);
            // TODO : other paints :)
        } finally {
            g2.dispose();
        }
    }


    private void drawTitle(Graphics2D g2) {
        g2.setFont(f);
        g2.setColor(Color.WHITE);

        String title = "Swingy";
        FontMetrics fm = g2.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        int titleX = (getWidth() - titleWidth) / 2;
        int titleY = 150;

        g2.setColor(new Color(0, 0, 0, 100));
        g2.drawString(title, titleX + 3, titleY + 3);

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX, titleY);
    }

}
