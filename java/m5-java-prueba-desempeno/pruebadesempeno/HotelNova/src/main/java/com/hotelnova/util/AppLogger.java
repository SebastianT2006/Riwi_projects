package com.hotelnova.util;

import com.hotelnova.config.AppConfig;

import java.io.File;
import java.io.IOException;
import java.util.logging.*;

/**
 * Central logger for HotelNova.
 * Writes to both console and the log file defined in config.properties.
 */
public class AppLogger {

    private static final Logger LOGGER = Logger.getLogger("HotelNova");
    private static boolean initialised = false;

    private AppLogger() {}

    public static Logger get() {
        if (!initialised) init();
        return LOGGER;
    }

    private static synchronized void init() {
        if (initialised) return;
        try {
            String logPath = AppConfig.getInstance().getLogFile();
            new File(logPath).getParentFile().mkdirs();

            FileHandler fileHandler = new FileHandler(logPath, true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.ALL);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);

            LOGGER.addHandler(fileHandler);
            LOGGER.addHandler(consoleHandler);
            LOGGER.setUseParentHandlers(false);
            LOGGER.setLevel(Level.ALL);

            initialised = true;
        } catch (IOException e) {
            System.err.println("Could not initialise logger: " + e.getMessage());
        }
    }
}
