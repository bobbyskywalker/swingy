package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.util.GameMessenger;
import com.warsaw42.swingy.validation.MovementInput;
import com.warsaw42.swingy.entity.villain.Villain;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class GameplayManager {

    private static final Random randomGen = new Random();

    private GameplayManager() {}

    public static void heroMove(Player player, final String input) {
        MovementInput dirInput = new MovementInput(input);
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

    /**
     * @return true means a successful run, false means fight
     */
    public static boolean simPlayerRun() {
        return randomGen.nextBoolean();
    }

    /**
     * @return true means a fight won, false - lost
     */
    private static boolean simFightOutcome(Player player, Villain villain, @Nullable GuiController parent) {
        int playerAttack = player.getAttackPower();
        int playerDefense = player.getDefensePoints();
        int playerLevel = player.getLevel();
        int villainPower = villain.getPower();

        double playerLuck = 0.9 + randomGen.nextDouble() * 0.2;
        double villainLuck = 0.9 + randomGen.nextDouble() * 0.2;

        // steady growth as they call it
        double playerScaling = 1.1 + (playerLevel * 0.10);
        double playerCombatPower = ((playerAttack * 1.1) + (playerDefense * 0.9))
                * playerScaling * playerLuck;

        // villain growth
        double villainScaling = 1.6 + (playerLevel * 0.15);
        double villainCombatPower = villainPower * villainScaling * villainLuck;

        // unpredictability ;)
        playerCombatPower *= 0.9 + randomGen.nextDouble() * 0.2;
        villainCombatPower *= 0.9 + randomGen.nextDouble() * 0.2;

        String fightBreakdown = String.format(GameMessenger.FIGHT_BREAKDOWN,
                playerCombatPower, villainCombatPower);

        if (parent == null) {
            GameMessenger.println(fightBreakdown);
        } else {
            parent.printTextAreaGameMsg(fightBreakdown);
        }

        return playerCombatPower >= villainCombatPower;
    }

    private static String simItemDrop() {
        final String[] options = {"SWORD", "ARMOR", "HELM"};
        double dropChance = 0.15;
        if (randomGen.nextDouble() < dropChance) {
            return options[randomGen.nextInt(options.length)];
        }
        return null;
    }

    public static int calcRewardXP(Player player, Villain villain) {
        int heroLevel = player.getLevel();
        int villainPower = villain.getPower();

        int xpNext = (heroLevel + 1) * 1000 + heroLevel * heroLevel * 450;
        int xpCurrent = heroLevel * 1000 + (heroLevel - 1) * (heroLevel - 1) * 450;
        int xpGap = xpNext - xpCurrent;

        // ~(level + 1) fights to level up
        double baseXP = xpGap / (double) (heroLevel + 1);

        double difficultyFactor = Math.min(1.5, villainPower / (heroLevel * 3.5));

        double xp = baseXP * difficultyFactor * (0.9 + randomGen.nextDouble() * 0.2);

        return (int) Math.max(20, xp);
    }

    /* null shall be passed as parent from the console controller */
    @SuppressWarnings("java:S3776")
    public static void simulateFight(Player player, Villain villain, Coordinates prevPos, Map currentMap, @Nullable GuiController parent) {
        if (simFightOutcome(player, villain, parent)) {
            String item = simItemDrop();
            if (item != null) {

                if (parent == null)
                    GameMessenger.println(AnsiCodes.CYAN + GameMessenger.ITEM_OBTAIN + item + "!" + AnsiCodes.RESET);
                else
                    parent.printTextAreaGameMsg(GameMessenger.ITEM_OBTAIN + item + "!");

                player.tryEquip(item);
            }
            int xp = calcRewardXP(player, villain);

            if (parent == null)
                GameMessenger.println(AnsiCodes.GREEN + GameMessenger.FIGHT_WON + xp + " experience." + AnsiCodes.RESET);
            else
                parent.printTextAreaGameMsg(GameMessenger.FIGHT_WON + xp + " experience.");

            player.setCurrentXP(player.getCurrentXP() + xp);
            if (player.getCurrentXP() >= player.getRequiredXP()) {
                GamePanel.levelPlayerUp();

                if (parent == null)
                    GameMessenger.println(AnsiCodes.PURPLE + GameMessenger.LVL_UP + player.getLevel() + "!" + AnsiCodes.RESET);
                else
                    parent.printTextAreaGameMsg(GameMessenger.LVL_UP + player.getLevel() + "!");
            }
            currentMap.getVillains().remove(villain);
        } else {

            if (parent == null)
                GameMessenger.println(AnsiCodes.RED + GameMessenger.DEFEAT + AnsiCodes.RESET);
            else
                parent.printTextAreaGameMsg(GameMessenger.DEFEAT);

            player.setCoordinates(prevPos);
            player.setHitPoints(player.getHitPoints() - 1);
        }
    }
}
