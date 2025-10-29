package com.warsaw42.swingy.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.XMLFormatter;

public class GameLogger {
    private GameLogger() {}

    public static void configLogger() throws IOException {
        Path logDir = Path.of("log");
        Files.createDirectories(logDir);

        String logFileName = "log/log-" + UUID.randomUUID() + ".xml";

        FileHandler fileHandler = new FileHandler(logFileName, true);
        fileHandler.setFormatter(new XMLFormatter());
        fileHandler.setLevel(Level.ALL);

        Logger root = Logger.getLogger("");
        for (var h : root.getHandlers()) root.removeHandler(h);
        root.setLevel(Level.WARNING);

        Logger gameLogger = Logger.getLogger("com.warsaw42.swingy");
        gameLogger.addHandler(fileHandler);
        gameLogger.setUseParentHandlers(false);
        gameLogger.setLevel(Level.INFO);

        gameLogger.info(() -> "Logger configured. Writing to " + logFileName);
    }

    public static Logger getLogger() {
        return Logger.getLogger(GameLogger.class.getPackageName());
    }
}

