package com.warsaw42.swingy.ui.menu;

import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.view.GuiView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HeroSelectionMenu extends AbstractMenu {

    private final List<String> menuOptions = new ArrayList<>();
    private final transient List<HeroDisplayRecord> heroList;

    private void initMenuOptions() {
        for (HeroDisplayRecord h : heroList) {
            menuOptions.add(h.id() + " | " + h.name() + " | " + h.archetype() + " | " + h.level());
        }
    }

    public HeroSelectionMenu(GuiView pViewRef, GuiView.menuID pMenuID, List<HeroDisplayRecord> heroList) {
        super(pViewRef, pMenuID);
        this.heroList = heroList;
        initMenuOptions();
        for (String o : menuOptions)
            System.out.println(o);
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
    }

    private void drawOptions(Graphics2D g2) {}

    @Override
    protected void drawMenuComponents(Graphics2D g2) {
        drawInstructions(g2);
//        drawOptions();
    }

    @Override
    public String[] getMenuOptions() {
        return new String[0];
    }
}
