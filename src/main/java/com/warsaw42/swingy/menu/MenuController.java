package com.warsaw42.swingy.menu;

import com.warsaw42.swingy.controller.GamePanel;
import com.warsaw42.swingy.view.GuiView;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/* DESIGNED FOR GUI VIEW */

public record MenuController(AbstractMenu menuRef) implements KeyListener {

    void handleMainMenuInput(final int keyCode, final int numOptions) {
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
                    menuRef.updateGameState(GamePanel.GameState.HERO_CREATION);
                else if (selectedOption == 1)
                    menuRef.updateGameState(GamePanel.GameState.HERO_SELECTION);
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

    void handleHeroCreationInput(final int keyCode, final int numOptions) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
                menuRef.setSelectedOption((menuRef.getSelectedOption() - 1 + numOptions) % numOptions);
                break;

            case KeyEvent.VK_RIGHT:
                menuRef.setSelectedOption((menuRef.getSelectedOption() + 1) % numOptions);
                break;

            case KeyEvent.VK_ENTER:
                // TODO: update the game state or handle errors
//                int selectedOption = menuRef.getSelectedOption();
//                if (selectedOption == 0)
//                    return;
//                else if (selectedOption == 1)
//                    return ;
//                else if (selectedOption == 2)
//                    return ;
                break;

            case KeyEvent.VK_ESCAPE:
                System.exit(0);
                break;

            default:
                break;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        String[] menuOptions = menuRef.getMenuOptions();
        final int numOptions = menuOptions.length;

        GuiView.menuID id = menuRef.getMenuId();

        if (id == GuiView.menuID.MAIN_MENU)
            handleMainMenuInput(keyCode, numOptions);
        else if (id == GuiView.menuID.HERO_CREATION_MENU)
            handleHeroCreationInput(keyCode, numOptions);
        menuRef.repaint();
    }

    @Override
    public void keyReleased(KeyEvent keyEvent) { /* Unused in the main menu */ }

    @Override
    public void keyTyped(KeyEvent keyEvent) { /* Unused in the main menu */ }
}
