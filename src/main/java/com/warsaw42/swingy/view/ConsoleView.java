package com.warsaw42.swingy.view;

import com.warsaw42.swingy.controller.ConsoleController;
import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.database.DatabaseManager;
import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Scanner;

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
    private final ConsoleController inputHandler = new ConsoleController(this, IN);

    @Override
    public void drawMenu() {
        System.out.println(AnsiCodes.PURPLE + GAME_SIGNATURE + AnsiCodes.RESET);
        System.out.println("Welcome to swingy!");
        System.out.println("Type commands to perform actions!");
        System.out.println(" N) New Hero\n L) Load Hero\n Q) Quit");

        getInput(null, null);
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

        getInput(null, null);
    }

    public void runHeroLoading(List<HeroDisplayRecord> heroList) {
        System.out.println(AnsiCodes.CYAN + "Select a hero from the list by typing its ID.\n" + AnsiCodes.RESET);
        System.out.println(AnsiCodes.UNDERLINE + "ID | NAME | ARCHETYPE | LEVEL\n" + AnsiCodes.RESET);

        assert heroList != null;
        for (HeroDisplayRecord hero : heroList) {
            System.out.println(AnsiCodes.BOLD + hero.id() + " | " + hero.name() + " | " + hero.archetype() + " | " + hero.level() + "\n" + AnsiCodes.RESET);
        }
        getInput(null, null);
    }

    private void displayPlayerStats(Player player, Map currentMap) {
        System.out.println(AnsiCodes.PURPLE + player.getName() + ", the " + player.getClassType() + AnsiCodes.RESET);
        System.out.println(AnsiCodes.GREEN + "LEVEL " + player.getLevel() + " (" + player.getCurrentXP() + " / " + player.getRequiredXP() + "XP)" + AnsiCodes.RESET);
        String weaponBonus = player.isWeaponEquipped() ? " (Sword)" : "";
        System.out.println(AnsiCodes.CYAN + "Attack: " + player.getAttackPower() + weaponBonus + AnsiCodes.RESET);
        String armorBonus = player.isArmorEquipped() ? " (Armor)" : "";
        System.out.println(AnsiCodes.CYAN + "Defense: " + player.getDefensePoints() + armorBonus + AnsiCodes.RESET);
        String helmBonus = player.isHelmEquipped() ? "(Helm)" : "";
        System.out.println(AnsiCodes.CYAN + "HP: " + player.getHitPoints() + helmBonus + AnsiCodes.RESET);
        Coordinates coords = player.getCoordinates();
        System.out.println(AnsiCodes.BOLD + "CURRENT MAP SIZE: " + currentMap.getSize() + " | " + "HERO POSITION: " + coords.getX() + ", " + coords.getY());
    }

    private void displayMap(Player player, Map currentMap) {
        final int mapSize = currentMap.getSize();
        final Coordinates playerPos = player.getCoordinates();
        final int pX = playerPos.getX();
        final int pY = playerPos.getY();

        for (int y = 0; y < mapSize; y++) {
            for (int x = 0; x < mapSize; x++) {
                if (pY == y && pX == x) {
                    System.out.print("H ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }

    @Override
    public void runGame(Player player, Map currentMap) {
        displayMap(player, currentMap);
        displayPlayerStats(player, currentMap);
        if (GamePanel.checkGameOver())
            return ;
        getInput(player, currentMap);
    }

    @Override
    public void runGameWon(Player player) throws InterruptedException {
        System.out.println(AnsiCodes.BOLD + "After years of journey " + player.getName() + " has finally reached his new home....." + AnsiCodes.RESET);
        System.out.println(AnsiCodes.GREEN + "Congratulations! You have completed the game." + AnsiCodes.RESET);
        System.out.println("Credits: https://github.com/bobbyskywalker");
        Thread.sleep(6000);
        updateGameStateOffInput(GamePanel.GameState.MENU);
    }

    @Override
    public void runGameOver(Player player) throws InterruptedException {
        System.out.println(AnsiCodes.BOLD + "Unfortunately, " + player.getName() + " has fallen into the void of eternity...." + AnsiCodes.RESET);
        System.out.println(AnsiCodes.RED + "GAME OVER" + AnsiCodes.RESET);
        System.out.println("Credits: https://github.com/bobbyskywalker");
        Thread.sleep(6000);
        updateGameStateOffInput(GamePanel.GameState.MENU);
    }

    @Override
    public void updateGameStateOffInput(GamePanel.GameState newState) {
        GamePanel.setCurrentGameState(newState);
    }

    /**
     * Gets & validates the input
     * Performs the suitable actions & updates by delegating the logic to the InputHandler.
     */
    private void getInput(@Nullable Player player, @Nullable Map currentMap) {
        String raw = IN.nextLine();
        String normalized = raw == null ? "" : raw.trim().toUpperCase();

        switch (GamePanel.getCurrentGameState()) {
            case MENU:
                inputHandler.handleMenuInput(normalized);
                break;
            case HERO_CREATION:
                inputHandler.handleHeroCreationInput(normalized);
                break;
            case HERO_SELECTION:
                inputHandler.handleHeroSelectionInput(normalized);
                break;
            case GAMEPLAY:
                assert player != null;
                assert currentMap != null;
                inputHandler.handleGameplayInput(normalized, player, currentMap);
                break;
            default:
                break;
        }
    }
}
