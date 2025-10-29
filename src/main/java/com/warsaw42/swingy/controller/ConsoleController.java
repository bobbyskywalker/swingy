package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.util.GameMessenger;
import com.warsaw42.swingy.validation.*;
import com.warsaw42.swingy.view.View;
import com.warsaw42.swingy.entity.villain.Villain;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

/**
 * The type Console input handler.
 * DESIGNED FOR CONSOLE VIEW
 */
public record ConsoleController(View viewRef, Scanner IN) {

    private static final Validator VALIDATOR;

    static {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VALIDATOR = factory.getValidator();
        }
    }

    /**
     * Handle menu input by validating and updating the game state if necessary.
     *
     * @param normalized the normalized input string
     */
    public void handleMenuInput(final String normalized) {
        MenuInput req = new MenuInput(normalized);

        Set<ConstraintViolation<MenuInput>> violations = VALIDATOR.validate(req);
        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            GameMessenger.println(AnsiCodes.RED + GameMessenger.FAIL_MARKER + msg + AnsiCodes.RESET);
        }

        switch (normalized) {
            case "N" -> {
                GameMessenger.println(AnsiCodes.GREEN + GameMessenger.STARTING_NEW_HERO + AnsiCodes.RESET);
                viewRef.updateGameStateOffInput(GamePanel.GameState.HERO_CREATION);
            }
            case "L" -> viewRef.updateGameStateOffInput(GamePanel.GameState.HERO_SELECTION);
            case "Q" -> {
                GameMessenger.println(AnsiCodes.PURPLE + GameMessenger.GOODBYE + AnsiCodes.RESET);
                System.exit(1);
            }
            default -> { /**/ }
        }
    }

    /**
     * Handle hero creation input by validating and initializing the Player instance.
     *
     * @param classInput the normalized archetype ID input string
     */
    public void handleHeroCreationInput(final String classInput) {
        /* ARCHETYPE validation */
        Set<ConstraintViolation<HeroCreationInput>> violations =
                VALIDATOR.validateValue(HeroCreationInput.class, "heroClass", classInput);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            GameMessenger.println(AnsiCodes.RED + GameMessenger.FAIL_MARKER + msg + AnsiCodes.RESET);
            return;
        }

        GameMessenger.println(AnsiCodes.CYAN + GameMessenger.CLASS_SELECTED + AnsiCodes.RESET);
        String raw = IN.nextLine();
        String normalizedName = raw == null ? "" : raw.trim();

        /* NAME validation */
        violations = VALIDATOR.validateValue(HeroCreationInput.class, "heroName", normalizedName);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            GameMessenger.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            return;
        }

        HeroCreationInput fullInput = new HeroCreationInput(classInput, normalizedName);

        String heroName = fullInput.getHeroName();
        String heroClass = fullInput.getHeroClass();

        GameMessenger.println(AnsiCodes.GREEN + GameMessenger.HERO_CREATED
                + heroName + " the "
                + heroClass + AnsiCodes.RESET + "\n\n");

        GamePanel.setPlayer(new Player(heroName, heroClass));
        viewRef.updateGameStateOffInput(GamePanel.GameState.GAMEPLAY);
    }

    public void handleHeroSelectionInput(final String selection) {
        Set<ConstraintViolation<HeroSelectionInput>> violations =
                VALIDATOR.validateValue(HeroSelectionInput.class, "heroID", selection);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            GameMessenger.println(AnsiCodes.RED + GameMessenger.FAIL_MARKER + msg + AnsiCodes.RESET);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(selection);
        } catch (NumberFormatException e) {
            GameMessenger.println(AnsiCodes.RED + GameMessenger.INVALID_ID + AnsiCodes.RESET);
            return ;
        }

        if (!GamePanel.isHeroIdInDatabase(id)) {
            GameMessenger.println(AnsiCodes.RED + GameMessenger.UNKNOWN_ID + AnsiCodes.RESET);
            return ;
        }

        GamePanel.loadHero(id);
    }

    /**
     * Interface element of handleGameplayInput()
     */
    private void handleMovementInput(Player player, String normalized) {
        Set<ConstraintViolation<MovementInput>> violations =
                VALIDATOR.validateValue(MovementInput.class, "heroMovementDir", normalized);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            GameMessenger.println(AnsiCodes.RED + GameMessenger.FAIL_MARKER + msg + AnsiCodes.RESET);
            return;
        }

        if (Objects.equals(normalized, "save") || Objects.equals(normalized, "SAVE")) {
            GamePanel.saveCurrentGameState();
            GameMessenger.println(AnsiCodes.YELLOW + GameMessenger.GAME_SAVED + AnsiCodes.RESET);
            return ;
        }

        if (Objects.equals(normalized, "WINDOW") || Objects.equals(normalized, "window")) {
            GamePanel.switchViewMode();
            return;
        }

        GameplayController.heroMove(player, normalized);
    }

    private void handleFightInput(Villain villain, Player player, final Coordinates prevPos, Map currentMap) {
        boolean fightResolved = false;

        while (!fightResolved) {
            GameMessenger.println(AnsiCodes.RED + GameMessenger.VILLAIN_ATTACKED + AnsiCodes.RESET);
            GameMessenger.println(AnsiCodes.UNDERLINE + GameMessenger.VILLAIN_POWER + villain.getPower() + AnsiCodes.RESET);
            String raw = IN.nextLine();
            String normalized = raw == null ? "" : raw.trim().toUpperCase();

            Set<ConstraintViolation<FightInput>> violations =
                    VALIDATOR.validateValue(FightInput.class, "heroFightCommand", normalized);

            if (!violations.isEmpty()) {
                String msg = violations.iterator().next().getMessage();
                GameMessenger.println(AnsiCodes.RED + GameMessenger.FAIL_MARKER + msg + AnsiCodes.RESET);
            }

            FightInput fightInput = new FightInput(normalized);
            String cmd = fightInput.getHeroFightCommand();
            switch (cmd) {
                case "RUN":
                    if (GamePanel.simPlayerRun()) {
                        GameMessenger.println(AnsiCodes.BLUE + GameMessenger.RUN_SUCCESS + AnsiCodes.RESET);
                        player.setCoordinates(prevPos);
                    } else {
                        GameMessenger.println(AnsiCodes.BLUE + GameMessenger.RUN_FAIL + AnsiCodes.RESET);
                        GameplayController.simulateFight(player, villain, prevPos, currentMap, null);
                    }
                    fightResolved = true;
                    player.setInFight(false);
                    break;
                case "FIGHT":
                    GameMessenger.println(AnsiCodes.BLUE + GameMessenger.FIGHT_START + AnsiCodes.RESET);
                    GameplayController.simulateFight(player, villain, prevPos, currentMap, null);
                    fightResolved = true;
                    player.setInFight(false);
                    break;
                default:
            }
        }
    }

    /**
     * Handle gameplay input during all game states.
     *
     * @param normalized the normalized input String
     * @param player     the player instance
     */
    public void handleGameplayInput(final String normalized, Player player, Map currentMap) {
        Coordinates pos = player.getCoordinates();
        Coordinates prevPos = new Coordinates(pos.getX(), pos.getY());

        if (!player.isInFight())
            handleMovementInput(player, normalized);
        Villain v = currentMap.isPlayerOnEnemyPos(player);
        if (v != null)
            handleFightInput(v, player, prevPos, currentMap);
    }
}
