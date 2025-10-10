package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.validation.HeroCreationInput;
import com.warsaw42.swingy.validation.MenuInput;
import com.warsaw42.swingy.validation.MovementInput;
import com.warsaw42.swingy.validation.FightInput;
import com.warsaw42.swingy.view.View;
import com.warsaw42.swingy.villain.Villain;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.awt.*;
import java.util.Scanner;
import java.util.Set;

/**
 * The type Console input handler.
 * DESIGNED FOR CONSOLE VIEW
 */
public record ConsoleInputHandler(View viewRef, Scanner IN) {

    private static final Validator VALIDATOR;

    static {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            VALIDATOR = factory.getValidator();
        }
    }

    /**
     * Handle menu input by validating & updating the game state if necessary.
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

        MovementInput dirInput = new MovementInput(normalized);
        String dir = dirInput.getHeroMovementDir();
        int[] delta = switch (dir) {
            case "N" -> new int[]{0, -1};
            case "S" -> new int[]{0, 1};
            case "W" -> new int[]{-1, 0};
            case "E" -> new int[]{1, 0};
            default -> new int[]{0, 0};
        };
        int x = delta[0];
        int y = delta[1];

        player.move(x, y);
    }

    private void simulateFight(Player player, Villain villain, Coordinates prevPos, Map currentMap) {
        if (GamePanel.simFight(player, villain)) {
            String item = GamePanel.simItemDrop();
            if (item != null) {
                System.out.println(AnsiCodes.CYAN + "You received a " + item + "!" + AnsiCodes.RESET);
                player.tryEquip(item);
            }
            int xp = GamePanel.calcRewardXP(villain);
            System.out.println(AnsiCodes.GREEN + "You won! Congratulations. You gained " + xp + " experience." + AnsiCodes.RESET);
            player.setCurrentXP(player.getCurrentXP() + xp);
            if (player.getCurrentXP() >= player.getRequiredXP()) {
                GamePanel.levelPlayerUp();
                System.out.println(AnsiCodes.PURPLE + "Congratulations! You reached level " + player.getLevel() + "!" + AnsiCodes.RESET);
            }
            currentMap.getVillains().remove(villain);
        } else {
            System.out.println(AnsiCodes.RED + "Defeat! You lose one HP point." + AnsiCodes.RESET);
            player.setCoordinates(prevPos);
            player.setHitPoints(player.getHitPoints() - 1);
        }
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
                        simulateFight(player, villain, prevPos, currentMap);
                    }
                    fightResolved = true;
                    player.setInFight(false);
                    break;
                case "FIGHT":
                    System.out.println(AnsiCodes.BLUE + "Let the games begin..." + AnsiCodes.RESET);
                    simulateFight(player, villain, prevPos, currentMap);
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
