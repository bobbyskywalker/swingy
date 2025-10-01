package com.warsaw42.swingy.view;

import com.warsaw42.swingy.util.AnsiCodes;

public class ConsoleView implements View {
    private static final String gameSignature = """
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

    @Override
    public void drawMenu() {
        System.out.println(AnsiCodes.PURPLE + gameSignature + AnsiCodes.RESET);
        System.out.println("Welcome to swingy!");
        System.out.println("Type commands to perform actions!");
        System.out.println(" N) New Hero\n L) Load Hero\n Q) Quit");
    }

    @Override
    public void updateMenu() {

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
    public void getInput() {

    }
}
