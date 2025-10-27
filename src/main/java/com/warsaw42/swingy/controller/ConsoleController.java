package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.validation.*;
import com.warsaw42.swingy.view.View;
import com.warsaw42.swingy.villain.Villain;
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
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
        }

        switch (normalized) {
            case "N" -> {
                System.out.println(AnsiCodes.GREEN + "Starting a new hero...\n" + AnsiCodes.RESET);
                viewRef.updateGameStateOffInput(GamePanel.GameState.HERO_CREATION);
            }
            case "L" -> {
                viewRef.updateGameStateOffInput(GamePanel.GameState.HERO_SELECTION);
            }
            case "Q" -> {
                System.out.println(AnsiCodes.PURPLE + "Goodbye!" + AnsiCodes.RESET);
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
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            return;
        }

        System.out.println(AnsiCodes.CYAN + "Class selected! Now enter your hero's name:" + AnsiCodes.RESET);
        String raw = IN.nextLine();
        String normalizedName = raw == null ? "" : raw.trim();

        /* NAME validation */
        violations = VALIDATOR.validateValue(HeroCreationInput.class, "heroName", normalizedName);

        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            return;
        }

        HeroCreationInput fullInput = new HeroCreationInput(classInput, normalizedName);

        String heroName = fullInput.getHeroName();
        String heroClass = fullInput.getHeroClass();

        System.out.println(AnsiCodes.GREEN + "✔ Hero created: "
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
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(selection);
        } catch (NumberFormatException e) {
            System.out.println(AnsiCodes.RED + "Invalid number. Please try again." + AnsiCodes.RESET);
            return ;
        }

        if (!GamePanel.isHeroIdInDatabase(id)) {
            System.out.println(AnsiCodes.RED + "Unknown ID, please try again." + AnsiCodes.RESET);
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
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            return;
        }

        if (Objects.equals(normalized, "save") || Objects.equals(normalized, "SAVE")) {
            GamePanel.saveCurrentGameState();
            System.out.println(AnsiCodes.YELLOW + "Game Saved!" + AnsiCodes.RESET);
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
            System.out.println(AnsiCodes.RED + "A villain has attacked you! Do you want to FIGHT or RUN?" + AnsiCodes.RESET);
            System.out.println(AnsiCodes.UNDERLINE + "Villain power: " + villain.getPower() + AnsiCodes.RESET);
            String raw = IN.nextLine();
            String normalized = raw == null ? "" : raw.trim().toUpperCase();

            Set<ConstraintViolation<FightInput>> violations =
                    VALIDATOR.validateValue(FightInput.class, "heroFightCommand", normalized);

            if (!violations.isEmpty()) {
                String msg = violations.iterator().next().getMessage();
                System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
            }

            FightInput fightInput = new FightInput(normalized);
            String cmd = fightInput.getHeroFightCommand();
            switch (cmd) {
                case "RUN":
                    if (GamePanel.simPlayerRun()) {
                        System.out.println(AnsiCodes.BLUE + "You sucessfully ran away!" + AnsiCodes.RESET);
                        player.setCoordinates(prevPos);
                    } else {
                        System.out.println(AnsiCodes.BLUE + "You failed to run away, you need to fight!" + AnsiCodes.RESET);
                        GameplayController.simulateFight(player, villain, prevPos, currentMap, null);
                    }
                    fightResolved = true;
                    player.setInFight(false);
                    break;
                case "FIGHT":
                    System.out.println(AnsiCodes.BLUE + "Let the games begin..." + AnsiCodes.RESET);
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
