package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.ui.menu.AbstractMenu;
import com.warsaw42.swingy.ui.play.PlayWindow;
import com.warsaw42.swingy.util.GameMessenger;
import com.warsaw42.swingy.validation.FightInput;
import com.warsaw42.swingy.validation.HeroCreationInput;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.validation.MovementInput;
import com.warsaw42.swingy.view.GuiView;
import com.warsaw42.swingy.entity.villain.Villain;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Level;

/**
 * Key Input-based Menu controller.
 * DESIGNED FOR GUI VIEW
 */
public record GuiController(AbstractMenu menuRef) implements KeyListener {

    private static Coordinates storedPrevPos;

    private static final Validator VALIDATOR;
    static {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VALIDATOR = factory.getValidator();
        }
    }

    private String verifySelectedArchetype(int selectedOption) {
        if (selectedOption == 0)
            return "KNIGHT";
        else if (selectedOption == 1)
            return "ROGUE";
        else if (selectedOption == 2)
            return "NECROMANCER";
        return null;
    }

    private boolean validatePlayerName(String archetype, String name) {
        String normalizedName = name == null ? "" : name.trim().toUpperCase();
        HeroCreationInput req = new HeroCreationInput(archetype, normalizedName);

        Set<ConstraintViolation<HeroCreationInput>> violations = VALIDATOR.validate(req);
        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            JOptionPane.showMessageDialog(null, msg, "Error!", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    /**
     * Handles main menu key input.
     *
     * @param keyCode    the key code
     * @param numOptions the number of available options in the main menu
     */
    private void handleMainMenuInput(final int keyCode, final int numOptions) {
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

    /**
     * Handles Hero Creation menu key input.
     *
     * @param keyCode    the key code
     * @param numOptions the number of available options in the Hero Creation menu
     */
    private void handleHeroCreationInput(final int keyCode, final int numOptions) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
                menuRef.setSelectedOption((menuRef.getSelectedOption() - 1 + numOptions) % numOptions);
                break;

            case KeyEvent.VK_RIGHT:
                menuRef.setSelectedOption((menuRef.getSelectedOption() + 1) % numOptions);
                break;

            case KeyEvent.VK_ENTER:
                int selectedOption = menuRef.getSelectedOption();
                String name = JOptionPane.showInputDialog(null, GameMessenger.GUI_ENTER_NAME);
                String selectedArchetype = verifySelectedArchetype(selectedOption);
                if (validatePlayerName(selectedArchetype, name)) {
                    GamePanel.setPlayer(new Player(name, selectedArchetype));
                    menuRef.updateGameState(GamePanel.GameState.GAMEPLAY);
                }
                break;

            case KeyEvent.VK_ESCAPE:
                System.exit(0);
                break;

            default:
                break;
        }
    }

    public void printTextAreaGameMsg(final String msg) {
        JTextArea inputBox = ((PlayWindow) menuRef).getInputBox();
        inputBox.append("\n" + msg);
        ((PlayWindow) menuRef).setLastInputPosition(inputBox.getText().length());
        inputBox.setCaretPosition(inputBox.getDocument().getLength());
    }

    private void handleMovementInput(Player player, final String normalized) {
        Set<ConstraintViolation<MovementInput>> violations =
                VALIDATOR.validateValue(MovementInput.class, "heroMovementDir", normalized);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            printTextAreaGameMsg(msg);
            return;
        }

        if (Objects.equals(normalized, "save") || Objects.equals(normalized, "SAVE")) {
            GamePanel.saveCurrentGameState();
            printTextAreaGameMsg(GameMessenger.GAME_SAVED);
            return ;
        }

        if (Objects.equals(normalized, "window") || Objects.equals(normalized, "WINDOW")) {
            GamePanel.switchViewMode();
            return ;
        }

        GameplayController.heroMove(player, normalized);
    }

    private void printFightMsg(Villain villain) {
        printTextAreaGameMsg(GameMessenger.VILLAIN_ATTACKED);
        printTextAreaGameMsg(GameMessenger.VILLAIN_POWER + villain.getPower());
    }

    private void processFightCommand(String normalized, Villain villain, Player player, Coordinates prevPos, Map currentMap) {
        Set<ConstraintViolation<FightInput>> violations =
                VALIDATOR.validateValue(FightInput.class, "heroFightCommand", normalized);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            printTextAreaGameMsg(msg);
            return;
        }

        FightInput fightInput = new FightInput(normalized);
        String cmd = fightInput.getHeroFightCommand();
        switch (cmd) {
            case "RUN":
                if (GamePanel.simPlayerRun()) {
                    printTextAreaGameMsg(GameMessenger.RUN_SUCCESS);
                    player.setCoordinates(prevPos);
                } else {
                    printTextAreaGameMsg(GameMessenger.RUN_FAIL);
                    GameplayController.simulateFight(player, villain, prevPos, currentMap, this);
                }
                player.setInFight(false);
                break;
            case "FIGHT":
                printTextAreaGameMsg(GameMessenger.FIGHT_START);
                GameplayController.simulateFight(player, villain, prevPos, currentMap, this);
                player.setInFight(false);
                break;
            default:
                printTextAreaGameMsg(GameMessenger.GUI_INVALID_FIGHT_CMD);
        }
    }

    private void handleGameplayInput(final String input) {
        Player player = GamePanel.getPlayer();
        Map currentMap = GamePanel.getCurrentMap();
        Coordinates pos = player.getCoordinates();
        Coordinates prevPos = new Coordinates(pos.getX(), pos.getY());

        if (GamePanel.checkGameOver()) {
            return ;
        }

        if (!player.isInFight()) {
            handleMovementInput(player, input);
            Villain v = currentMap.isPlayerOnEnemyPos(player);
            if (v != null) {
                printFightMsg(v);
                player.setInFight(true);
                storePrevPos(prevPos);
            }
        } else {
            Villain v = currentMap.isPlayerOnEnemyPos(player);
            if (v != null) {
                Coordinates savedPrevPos = getStoredPrevPos();
                processFightCommand(input, v, player, savedPrevPos, currentMap);
            } else {
                player.setInFight(false);
            }
        }
    }

    private void handleInputBox(int keyCode) {
        PlayWindow playWindow = (PlayWindow) menuRef;
        JTextArea inputBox = playWindow.getInputBox();

        if (keyCode == KeyEvent.VK_ENTER) {
            String fullText = inputBox.getText();
            int lastPos = playWindow.getLastInputPosition();

            try {
                String input = fullText.substring(lastPos).trim().toUpperCase();
                handleGameplayInput(input);
            } catch (StringIndexOutOfBoundsException e) {
                inputBox.setText("");
                playWindow.setLastInputPosition(0);
                GameLogger.getLogger().log(Level.WARNING, "User cleared the input box, resetting.");
            }

            inputBox.append("\n> ");
            playWindow.setLastInputPosition(inputBox.getText().length());
            inputBox.setCaretPosition(inputBox.getDocument().getLength());
            menuRef.repaint();
        }
    }

    private void handleGameOverButton(int keyCode) {
        if (keyCode == KeyEvent.VK_ENTER) {
            menuRef.updateGameState(GamePanel.GameState.MENU);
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
        else if (id == GuiView.menuID.PLAY_WINDOW)
            handleInputBox(keyCode);
        else if (id == GuiView.menuID.GAME_OVER_MENU)
            handleGameOverButton(keyCode);
        menuRef.repaint();
    }

    @Override
    public void keyReleased(KeyEvent keyEvent) { /* Unused in the menus */ }

    @Override
    public void keyTyped(KeyEvent keyEvent) { /* Unused in the menus */ }

    private static void storePrevPos(Coordinates pos) {
        storedPrevPos = pos;
    }

    private static Coordinates getStoredPrevPos() {
        return storedPrevPos;
    }
}
