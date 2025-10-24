package com.warsaw42.swingy.ui.menu;

import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.view.GuiView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class HeroSelectionMenu extends AbstractMenu {

    private final List<String> menuOptions = new ArrayList<>();
    private final transient List<HeroDisplayRecord> heroList;
    private JScrollPane scrollPane;
    private JList<String> heroJList;

    private void initMenuOptions() {
        for (HeroDisplayRecord h : heroList) {
            menuOptions.add(h.id() + " | " + h.name() + " | " + h.archetype() + " | " + h.level());
        }
    }

    private void setupScrollableList() {
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String option : menuOptions) {
            listModel.addElement(option);
        }

        heroJList = new JList<>(listModel);
        heroJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        heroJList.setLayoutOrientation(JList.VERTICAL);

        heroJList.setFont(buttonFont);
        heroJList.setBackground(Color.BLACK);
        heroJList.setForeground(Color.WHITE);
        heroJList.setSelectionBackground(Color.BLUE);
        heroJList.setSelectionForeground(Color.WHITE);

        heroJList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    int selectedIndex = heroJList.getSelectedIndex();
                    if (selectedIndex != -1) {
                        int heroId = heroList.get(selectedIndex).id();
                        GamePanel.loadHero(heroId);
                    }
                }
            }
        });

        heroJList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int index = heroJList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        int heroId = heroList.get(index).id();
                        GamePanel.loadHero(heroId);
                    }
                }
            }
        });

        scrollPane = new JScrollPane(heroJList);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        setLayout(null);
        add(scrollPane);
    }

    public HeroSelectionMenu(GuiView pViewRef, GuiView.menuID pMenuID, List<HeroDisplayRecord> heroList) {
        super(pViewRef, pMenuID);
        this.heroList = heroList;
        initMenuOptions();
        setupScrollableList();
    }

    private void drawInstructions(Graphics2D g2) {
        String title = "Select your hero from the list below";
        String legend = "ID | NAME | ARCHETYPE | LEVEL";

        g2.setFont(buttonFont);
        FontMetrics fm = g2.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        int titleX = (getWidth() - titleWidth) / 2;
        int titleY = (getHeight() / 6);

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX + 3, titleY + 3);
        g2.setFont(signatureFont);
        g2.drawString(legend, titleX + 100, titleY + fm.getHeight() + 3);

        int scrollX = getWidth() / 6;
        int scrollY = titleY + fm.getHeight() + 40;
        int scrollWidth = getWidth() * 2 / 3;
        int scrollHeight = getHeight() / 2;

        scrollPane.setBounds(scrollX, scrollY, scrollWidth, scrollHeight);
    }

    @Override
    protected void drawMenuComponents(Graphics2D g2) {
        drawInstructions(g2);
    }

    @Override
    public String[] getMenuOptions() {
        return menuOptions.toArray(new String[0]);
    }

    public int getSelectedHeroId() {
        int selectedIndex = heroJList.getSelectedIndex();
        if (selectedIndex != -1) {
            return heroList.get(selectedIndex).id();
        }
        return -1;
    }
}