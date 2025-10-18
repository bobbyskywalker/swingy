package com.warsaw42.swingy.main;

import com.warsaw42.swingy.database.DatabaseManager;
import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.view.ConsoleView;
import com.warsaw42.swingy.view.GuiView;
import com.warsaw42.swingy.view.View;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Required argument: gui / console");
            System.exit(1);
        }
        View currentView = null;
        switch (args[0]) {
            case "gui":
                currentView = new GuiView();
                break;
            case "console":
                currentView = new ConsoleView();
                break;
            default:
                System.out.println("Unknown argument: " + args[0]);
                break;
        }
        try {
            GameLogger.configLogger();
            DatabaseManager.connect();
            GamePanel.setCurrentView(currentView);
            GamePanel.handleGameState();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
