package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.validation.HeroCreationInput;
import com.warsaw42.swingy.validation.MenuInput;
import com.warsaw42.swingy.validation.MovementInput;
import com.warsaw42.swingy.view.View;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Scanner;
import java.util.Set;

public record ConsoleInputHandler(View viewRef, Scanner IN) {

    private static final Validator VALIDATOR;

    static {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VALIDATOR = factory.getValidator();
        }
    }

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
                System.out.println(AnsiCodes.YELLOW + "Loading a hero..." + AnsiCodes.RESET);
                viewRef.updateGameStateOffInput(GamePanel.GameState.HERO_SELECTION);
            }
            case "Q" -> {
                System.out.println(AnsiCodes.PURPLE + "Goodbye!" + AnsiCodes.RESET);
                System.exit(1);
            }
            default -> {
                break;
            }
        }
    }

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

    public void handleGameplayInput(final String normalized, Player player) {
        if (!player.isInFight()) {
            Set<ConstraintViolation<MovementInput>> violations =
                    VALIDATOR.validateValue(MovementInput.class, "heroMovementDir", normalized);

            if (!violations.isEmpty()) {
                String msg = violations.iterator().next().getMessage();
                System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
                return;
            }

            MovementInput dirInput = new MovementInput(normalized);
            String dir = dirInput.getHeroMovementDir();
            int x, y;
            switch (dir) {
                case "n":
                    y = 1;
                    x = 0;
                    break;
                case "s":
                    y = -1;
                    x = 0;
                    break;
                case "w":
                    x = -1;
                    y = 0;
                    break;
                case "e":
                    x = 0;
                    y = -1;
                    break;
                default:
                    x = y = 0;
            }

            Coordinates playerPos = player.getCoordinates();
            player.setCoordinates(new Coordinates(playerPos.getX() + x, playerPos.getY() + y));
        }
        // TODO: in fight controls and handler
//        else {
//            Set<ConstraintViolation<FightInput>> violations =
//                    VALIDATOR.validateValue(HeroCreationInput.class, "heroClass", classInput);
//
//            if (!violations.isEmpty()) {
//                String msg = violations.iterator().next().getMessage();
//                System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
//            }
//        }
    }
}
