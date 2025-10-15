package com.warsaw42.swingy.controller;

import com.warsaw42.swingy.coordinates.Coordinates;
import com.warsaw42.swingy.map.Map;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.player.Player;
import com.warsaw42.swingy.util.AnsiCodes;
import com.warsaw42.swingy.validation.MovementInput;
import com.warsaw42.swingy.villain.Villain;
import org.jetbrains.annotations.Nullable;

public class GameplayController {

    private GameplayController() {}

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

    /* null shall be passed as parent from the console controller */
    public static void simulateFight(Player player, Villain villain, Coordinates prevPos, Map currentMap, @Nullable GuiController parent) {
        if (GamePanel.simFight(player, villain, parent)) {
            String item = GamePanel.simItemDrop();
            if (item != null) {

                if (parent == null)
                    System.out.println(AnsiCodes.CYAN + "You obtain a " + item + "!" + AnsiCodes.RESET);
                else
                    parent.printTextAreaGameMsg("You obtain a " + item + "!");

                player.tryEquip(item);
            }
            int xp = GamePanel.calcRewardXP(villain);

            if (parent == null)
                System.out.println(AnsiCodes.GREEN + "You won! Congratulations. You gained " + xp + " experience." + AnsiCodes.RESET);
            else
                parent.printTextAreaGameMsg("You won! Congratulations. You gained " + xp + " experience.");

            player.setCurrentXP(player.getCurrentXP() + xp);
            if (player.getCurrentXP() >= player.getRequiredXP()) {
                GamePanel.levelPlayerUp();

                if (parent == null)
                    System.out.println(AnsiCodes.PURPLE + "Congratulations! You reached level " + player.getLevel() + "!" + AnsiCodes.RESET);
                else
                    parent.printTextAreaGameMsg("Congratulations! You reached level " + player.getLevel() + "!");
            }
            currentMap.getVillains().remove(villain);
        } else {

            if (parent == null)
                System.out.println(AnsiCodes.RED + "Defeat! You lose one HP point." + AnsiCodes.RESET);
            else
                parent.printTextAreaGameMsg("Defeat! You lose one HP point.");

            player.setCoordinates(prevPos);
            player.setHitPoints(player.getHitPoints() - 1);
        }
    }
}
