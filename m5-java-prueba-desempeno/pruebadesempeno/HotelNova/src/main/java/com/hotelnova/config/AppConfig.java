package com.hotelnova.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton that centralises all application configuration.
 * Loads config.properties from the classpath.
 */
public class AppConfig {

    private static AppConfig instance;
    private final Properties props = new Properties();

    private AppConfig() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is == null) throw new RuntimeException("config.properties not found in classpath");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) instance = new AppConfig();
            }
        }
        return instance;
    }

    // ── Database ──────────────────────────────────────────────────
    public String getDbDriver()   { return props.getProperty("db.driver"); }
    public String getDbUrl()      { return props.getProperty("db.url"); }
    public String getDbUser()     { return props.getProperty("db.user"); }
    public String getDbPassword() { return props.getProperty("db.password"); }

    // ── Application ───────────────────────────────────────────────
    public String getAppName()    { return props.getProperty("app.name", "HotelNova"); }
    public String getViewType()   { return props.getProperty("view.type", "swing"); }

    // ── Business rules ────────────────────────────────────────────
    public double getTaxRate()    { return Double.parseDouble(props.getProperty("tax.rate", "0.19")); }
    public int    getMaxDays()    { return Integer.parseInt(props.getProperty("booking.max.days", "30")); }
    public String getCsvExportDir() { return props.getProperty("csv.export.dir", "exports/"); }
    public String getLogFile()    { return props.getProperty("log.file", "logs/app.log"); }
}
