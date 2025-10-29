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
    @SuppressWarnings("java:S3776")
    public static void simulateFight(Player player, Villain villain, Coordinates prevPos, Map currentMap, @Nullable GuiController parent) {
        if (GamePanel.simFight(player, villain, parent)) {
            String item = GamePanel.simItemDrop();
            if (item != null) {

                if (parent == null)
                    GameMessenger.println(AnsiCodes.CYAN + GameMessenger.ITEM_OBTAIN + item + "!" + AnsiCodes.RESET);
                else
                    parent.printTextAreaGameMsg(GameMessenger.ITEM_OBTAIN + item + "!");

                player.tryEquip(item);
            }
            int xp = GamePanel.calcRewardXP(villain);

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
