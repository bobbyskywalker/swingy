package com.warsaw42.swingy.view;

import com.warsaw42.swingy.controller.ConsoleInputHandler;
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
import org.jetbrains.annotations.Nullable;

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
    private final ConsoleInputHandler inputHandler = new ConsoleInputHandler(this, IN);

    @Override
    public void drawMenu() {
        System.out.println(AnsiCodes.PURPLE + GAME_SIGNATURE + AnsiCodes.RESET);
        System.out.println("Welcome to swingy!");
        System.out.println("Type commands to perform actions!");
        System.out.println(" N) New Hero\n L) Load Hero\n Q) Quit");

        getInput(null);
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

        getInput(null);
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
        getInput(player);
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

    private void getInput(@Nullable Player player) {
        String raw = IN.nextLine();
        String normalized = raw == null ? "" : raw.trim().toUpperCase();

        switch (GamePanel.getCurrentGameState()) {
            case MENU:
                inputHandler.handleMenuInput(normalized);
                break;
            case HERO_CREATION:
                inputHandler.handleHeroCreationInput(normalized);
                break;
            case GAMEPLAY:
                assert player != null;
                inputHandler.handleGameplayInput(normalized, player);
                break;
            default:
                break;
        }
    }
}
