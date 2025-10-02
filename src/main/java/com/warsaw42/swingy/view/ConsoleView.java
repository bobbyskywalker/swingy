package com.warsaw42.swingy.view;

import com.warsaw42.swingy.controller.GamePanel;
import com.warsaw42.swingy.menu.MenuInput;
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
                AnsiCodes.UNDERLINE + "\n* KNIGHT\n* ROGUE\n* NECROMANCER\n" + AnsiCodes.RESET);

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

    private void getInput() {
        String raw = IN.nextLine();
        String normalized = raw == null ? "" : raw.trim().toUpperCase();

        switch (GamePanel.getCurrentGameState()) {
            case MENU:
                handleMenuInput(normalized);
                break;
            default:
                break;
        }
    }
}
