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

    private static final Logger logger = Logger.getLogger(GameLogger.class.getName());

    private GameLogger() {
    }

    public static void configLogger() throws IOException {
        Path logDir = Path.of("log");
        Files.createDirectories(logDir);

        String uniqueId = UUID.randomUUID().toString();
        String logFileName = "log/log-" + uniqueId + ".xml";

        FileHandler fileHandler = new FileHandler(logFileName, true);
        fileHandler.setFormatter(new XMLFormatter());
        fileHandler.setLevel(Level.ALL);

        logger.addHandler(fileHandler);
        logger.setLevel(Level.ALL);

        String message = "Logger configured. Writing to " + logFileName;
        logger.log(Level.INFO, () -> message);
    }

    public static Logger getLogger() {
        return logger;
    }
}
