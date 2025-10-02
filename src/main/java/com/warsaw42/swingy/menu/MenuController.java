package com.warsaw42.swingy.menu;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class MenuController implements KeyListener {
    private final MainMenu menuRef;

    MenuController(MainMenu pMenuRef) {
        menuRef = pMenuRef;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        String[] menuOptions = menuRef.getMenuOptions();
        final int numOptions = menuOptions.length;

        switch (keyCode) {
            case KeyEvent.VK_UP:
                menuRef.setSelectedOption((menuRef.getSelectedOption() - 1 + numOptions) % numOptions);
                break;

            case KeyEvent.VK_DOWN:
                menuRef.setSelectedOption((menuRef.getSelectedOption() + 1) % numOptions);
                break;

            case KeyEvent.VK_ENTER:
                int selectedOption = menuRef.getSelectedOption();
                if (selectedOption == 0)
                    menuRef.updateGameState("HERO_CREATION");
                else if (selectedOption == 1)
                    menuRef.updateGameState("HERO_SELECTION");
                else if (selectedOption == 2)
                    System.exit(1);
                break;

            case KeyEvent.VK_ESCAPE:
                System.exit(0);
                break;

            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent keyEvent) { /* Unused in the main menu */ }

    @Override
    public void keyTyped(KeyEvent keyEvent) { /* Unused in the main menu */ }
}
