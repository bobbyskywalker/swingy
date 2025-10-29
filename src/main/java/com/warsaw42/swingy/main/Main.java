package com.warsaw42.swingy.main;

import com.warsaw42.swingy.database.DatabaseManager;
import com.warsaw42.swingy.log.GameLogger;
import com.warsaw42.swingy.panel.GamePanel;
import com.warsaw42.swingy.view.ConsoleView;
import com.warsaw42.swingy.view.GuiView;
import com.warsaw42.swingy.view.View;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;

public class Main {

    private static View identifySelectedView(String[] args) {
        return switch (args[0]) {
            case "gui" -> new GuiView();
            case "console" -> new ConsoleView();
            default -> {
                System.out.println("Unknown argument: " + args[0]);
                yield null;
            }
        };
    }

    private static void startGameSession(View currentView) throws InterruptedException {
        try (Connection ignored = DatabaseManager.connect()) {
            GamePanel.setCurrentView(currentView);
            GamePanel.handleGameState();
        } catch (SQLException e) {
            GameLogger.getLogger().log(Level.SEVERE, "DB connection failed", e);
        }
    }

    private static void runGame(View currentView) {
        try {
            GameLogger.configLogger();
            startGameSession(currentView);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            GameLogger.getLogger().log(Level.WARNING, "Main thread interrupted, shutting down...", ie);
        } catch (Exception e) {
            GameLogger.getLogger().log(Level.SEVERE, "Fatal error: ", e);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Required argument: gui / console");
            System.exit(1);
        }
        View currentView = identifySelectedView(args);
        if (currentView == null)
            System.exit(1);
        runGame(currentView);
    }
}
