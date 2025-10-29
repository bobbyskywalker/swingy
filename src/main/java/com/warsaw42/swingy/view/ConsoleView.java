package com.warsaw42.swingy.view;

import com.warsaw42.swingy.controller.ConsoleController;
import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.database.HeroDisplayRecord;
import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.util.GameMessenger;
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

    private final Scanner in;
    private final ConsoleController inputHandler;
    private volatile boolean active = true;

    public ConsoleView() {
        in = new Scanner(System.in);
        /* buf flush on view change */
        if (in.hasNextLine())
            in.nextLine();
        inputHandler = new ConsoleController(this, in);
    }

    public void dispose() {
        active = false;
        GameLogger.getLogger().info("[ConsoleView] Disposed.");
    }

    @Override
    public void drawMenu() {
        if (!active) return;
        GameMessenger.println(AnsiCodes.PURPLE + GAME_SIGNATURE + AnsiCodes.RESET);
        GameMessenger.println("Welcome to swingy!");
        GameMessenger.println("Type commands to perform actions!");
        GameMessenger.println(" N) New Hero\n L) Load Hero\n Q) Quit");
        getInput(null, null);
    }

    @Override
    public void runHeroCreation() {
        if (!active) return;
        GameMessenger.println(AnsiCodes.CYAN + "Select hero class by typing its name:" + AnsiCodes.RESET +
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
        if (!active) return;
        GameMessenger.println(AnsiCodes.CYAN + "Select a hero from the list by typing its ID.\n" + AnsiCodes.RESET);
        GameMessenger.println(AnsiCodes.UNDERLINE + "ID | NAME | ARCHETYPE | LEVEL\n" + AnsiCodes.RESET);
        for (HeroDisplayRecord hero : heroList)
            GameMessenger.println(AnsiCodes.BOLD + hero.id() + " | " + hero.name() + " | " + hero.archetype()
                    + " | " + hero.level() + "\n" + AnsiCodes.RESET);
        getInput(null, null);
    }

    private void displayPlayerStats(Player player, Map currentMap) {
        GameMessenger.println(AnsiCodes.PURPLE + player.getName() + ", the " + player.getClassType() + AnsiCodes.RESET);
        GameMessenger.println(AnsiCodes.GREEN + "LEVEL " + player.getLevel() + " (" + player.getCurrentXP()
                + " / " + player.getRequiredXP() + "XP)" + AnsiCodes.RESET);
        String weaponBonus = player.isWeaponEquipped() ? " (Sword)" : "";
        GameMessenger.println(AnsiCodes.CYAN + "Attack: " + player.getAttackPower() + weaponBonus + AnsiCodes.RESET);
        String armorBonus = player.isArmorEquipped() ? " (Armor)" : "";
        GameMessenger.println(AnsiCodes.CYAN + "Defense: " + player.getDefensePoints() + armorBonus + AnsiCodes.RESET);
        String helmBonus = player.isHelmEquipped() ? "(Helm)" : "";
        GameMessenger.println(AnsiCodes.CYAN + "HP: " + player.getHitPoints() + helmBonus + AnsiCodes.RESET);
        Coordinates coords = player.getCoordinates();
        GameMessenger.println(AnsiCodes.BOLD + "CURRENT MAP SIZE: " + currentMap.getSize()
                + " | HERO POSITION: " + coords.getX() + ", " + coords.getY());
    }

    private void displayMap(Player player, Map currentMap) {
        final int mapSize = currentMap.getSize();
        final Coordinates pos = player.getCoordinates();
        for (int y = 0; y < mapSize; y++) {
            for (int x = 0; x < mapSize; x++)
                GameMessenger.print((pos.getY() == y && pos.getX() == x) ? "H " : ". ");
            GameMessenger.println("");
        }
    }

    @Override
    public void runGame(Player player, Map currentMap) {
        if (!active) return;
        displayMap(player, currentMap);
        displayPlayerStats(player, currentMap);
        if (GamePanel.checkGameOver()) return;
        getInput(player, currentMap);
    }

    @Override
    public void runGameWon(Player player) throws InterruptedException {
        if (!active) return;
        GameMessenger.println(AnsiCodes.BOLD + "After years of journey " + player.getName()
                + " has finally reached his new home....." + AnsiCodes.RESET);
        GameMessenger.println(AnsiCodes.GREEN + "Congratulations! You have completed the game." + AnsiCodes.RESET);
        GameMessenger.println("Credits: https://github.com/bobbyskywalker");
        Thread.sleep(4000);
        updateGameStateOffInput(GamePanel.GameState.MENU);
    }

    @Override
    public void runGameOver(Player player) throws InterruptedException {
        if (!active) return;
        GameMessenger.println(AnsiCodes.BOLD + "Unfortunately, " + player.getName()
                + " has fallen into the void of eternity...." + AnsiCodes.RESET);
        GameMessenger.println(AnsiCodes.RED + "GAME OVER" + AnsiCodes.RESET);
        GameMessenger.println("Credits: https://github.com/bobbyskywalker");
        Thread.sleep(4000);
        updateGameStateOffInput(GamePanel.GameState.MENU);
    }

    @Override
    public void updateGameStateOffInput(GamePanel.GameState newState) {
        GamePanel.setCurrentGameState(newState);
    }

    private void getInput(@Nullable Player player, @Nullable Map currentMap) {
        if (!active) return;
        String raw;
        try {
            raw = in.nextLine();
        } catch (Exception e) {
            return; // scanner closed
        }

        String normalized = raw == null ? "" : raw.trim().toUpperCase();
        switch (GamePanel.getCurrentGameState()) {
            case MENU -> inputHandler.handleMenuInput(normalized);
            case HERO_CREATION -> inputHandler.handleHeroCreationInput(normalized);
            case HERO_SELECTION -> inputHandler.handleHeroSelectionInput(normalized);
            case GAMEPLAY -> {
                assert player != null;
                inputHandler.handleGameplayInput(normalized, player, currentMap);
            }
            default -> { /**/ }
        }
    }
}
