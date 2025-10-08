package com.warsaw42.swingy.view;

import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.validation.HeroCreationInput;
import com.warsaw42.swingy.validation.MenuInput;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Scanner;
import java.util.Set;

public class ConsoleView implements View {
    private static final String GAME_SIGNATURE = """
                             __                              \s
                            |                               s
      _______  __   __   __  $$ _______    ______   __    __s
     /       |   |   |  |  |         /       |    |  
    |  $$$$$$$| $$ | $$ | $$| $$| $$$$$$$|  $$$$$$| $$  | $$
     $$     | $$ | $$ | $$| $$| $$  | $$| $$  | $$| $$  | $$
     _$$$$$$| $$_/ $$_/ $$| $$| $$  | $$| $$__| $$| $$__/ $$
    |       $$ $$   $$   $$| $$| $$  | $$ $$    $$ $$    $$
     $$$$$$$   $$$$$$$$$  $$ $$   $$ _$$$$$$$ _$$$$$$$
                                          |  __| $$|  __| $$
                                           $$    $$ $$    $$
                                            $$$$$$   $$$$$$\s
    Created by agarbacz
    42 Warsaw 2025                                  
    """;

    private static final Scanner IN = new Scanner(System.in);
    private static final Validator VALIDATOR;
    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        VALIDATOR = factory.getValidator();
    }

    @Override
    public void drawMenu() {
        System.out.println(AnsiCodes.PURPLE + GAME_SIGNATURE + AnsiCodes.RESET);
        System.out.println("Welcome to swingy!");
        System.out.println("Type commands to perform actions!");
        System.out.println(" N) New Hero\n L) Load Hero\n Q) Quit");

        getInput();
    }

    @Override
    public void runHeroCreation() {
        System.out.println(AnsiCodes.CYAN + "Select hero class by typing its name:" + AnsiCodes.RESET +
                AnsiCodes.UNDERLINE +
                "\n* KNIGHT" + AnsiCodes.RESET + " → Balanced fighter, excels in defense." +
                "\n    • Attack: 3*" +
                "\n    • Defense: 5*" +
                "\n    • Hit Points: 4*" +

                AnsiCodes.UNDERLINE +
                "\n* ROGUE" + AnsiCodes.RESET + " → Fast and cunning, high damage but fragile." +
                "\n    • Attack: 5*" +
                "\n    • Defense: 2*" +
                "\n    • Hit Points: 3*" +

                AnsiCodes.UNDERLINE +
                "\n* NECROMANCER" + AnsiCodes.RESET + " → Master of dark arts, lower defense, high HP." +
                "\n    • Attack: 4*" +
                "\n    • Defense: 2*" +
                "\n    • Hit Points: 5*" +

                "\n\n" + AnsiCodes.RESET);

        getInput();
    }

    private void displayPlayerStats(Player player, Map currentMap) {
        System.out.println(AnsiCodes.PURPLE + player.getName() + ", the " + player.getClassType() + AnsiCodes.RESET);
        System.out.println(AnsiCodes.GREEN + "LEVEL " + player.getLevel() + " (" + player.getCurrentXP() + " / " + player.getRequiredXP() + "XP)" + AnsiCodes.RESET);
        System.out.println(AnsiCodes.CYAN + "Attack: " + player.getAttackPower() + AnsiCodes.RESET);
        System.out.println(AnsiCodes.CYAN + "Defense: " + player.getDefensePoints() + AnsiCodes.RESET);
        System.out.println(AnsiCodes.CYAN + "HP: " + player.getHitPoints() + AnsiCodes.RESET);
        Coordinates coords = player.getCoordinates();
        System.out.println(AnsiCodes.BOLD + "CURRENT MAP SIZE: " + currentMap.getSize() + " | " + "HERO POSITION: " + coords.getX() + ", " + coords.getY());
    }

    @Override
    public void runGame(Player player, Map currentMap) {
        displayPlayerStats(player, currentMap);
        getInput();
    }

    @Override
    public void renderMap() {

    }

    @Override
    public void displayHUD() {

    }

    @Override
    public void update() {

    }

    @Override
    public void updateMap() {

    }

    @Override
    public void updateHUD() {

    }

    @Override
    public void displayMessages() {

    }

    @Override
    public void updateMessages() {

    }

    @Override
    public void updateGameStateOffInput(GamePanel.GameState newState) {
        GamePanel.setCurrentGameState(newState);
    }

    private void handleMenuInput(String normalized) {
        MenuInput req = new MenuInput(normalized);

        Set<ConstraintViolation<MenuInput>> violations = VALIDATOR.validate(req);
        if (!violations.isEmpty()) {
            String msg = violations.iterator().next().getMessage();
            System.out.println(AnsiCodes.RED + "✖ " + msg + AnsiCodes.RESET);
        }

        switch (normalized) {
            case "N" -> {
                System.out.println(AnsiCodes.GREEN + "Starting a new hero...\n" + AnsiCodes.RESET);
                updateGameStateOffInput(GamePanel.GameState.HERO_CREATION);
            }
            case "L" -> {
                System.out.println(AnsiCodes.YELLOW + "Loading a hero..." + AnsiCodes.RESET);
                updateGameStateOffInput(GamePanel.GameState.HERO_SELECTION);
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

    private void handleHeroCreationInput(String classInput) {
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
        updateGameStateOffInput(GamePanel.GameState.GAMEPLAY);
    }


    private void getInput() {
        String raw = IN.nextLine();
        String normalized = raw == null ? "" : raw.trim().toUpperCase();

        switch (GamePanel.getCurrentGameState()) {
            case MENU:
                handleMenuInput(normalized);
                break;
            case HERO_CREATION:
                handleHeroCreationInput(normalized);
                break;
            default:
                break;
        }
    }
}
