package com.warsaw42.swingy.util;

public class GameMessenger {
    public static final String STARTING_NEW_HERO = "Starting a new hero...\n";
    public static final String GOODBYE = "Goodbye!";
    public static final String FAIL_MARKER = "✖ ";
    public static final String CLASS_SELECTED = "Class selected! Now enter your hero's name:";
    public static final String GUI_ENTER_NAME = "Enter your hero's name:";
    public static final String HERO_CREATED = "✔ Hero created: ";
    public static final String INVALID_ID = "Invalid number. Please try again.";
    public static final String UNKNOWN_ID = "Unknown ID, please try again.";
    public static final String GAME_SAVED = "Game Saved!";
    public static final String VILLAIN_ATTACKED = "A villain has attacked you! Do you want to FIGHT or RUN?";
    public static final String VILLAIN_POWER = "Villain power: ";
    public static final String RUN_SUCCESS = "You successfully ran away!";
    public static final String RUN_FAIL = "You failed to run away, you need to fight!";
    public static final String FIGHT_START = "Let the games begin...";
    public static final String ITEM_OBTAIN = "You obtain a ";
    public static final String FIGHT_WON = "You won! Congratulations. You gained ";
    public static final String LVL_UP = "Congratulations! You reached level ";
    public static final String DEFEAT = "Defeat! You lose one HP point.";
    public static final String FIGHT_BREAKDOWN = "Fight breakdown: Hero %.2f vs Villain %.2f";
    public static final String GUI_INVALID_FIGHT_CMD = "Invalid command. Please enter FIGHT or RUN.";

    private GameMessenger() {}

    public static void print(String message) {
        System.out.print(message);
    }

    public static void println(String message) {
        System.out.println(message);
    }
}
