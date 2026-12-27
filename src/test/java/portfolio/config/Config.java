package portfolio.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = new Properties();

    static {
        try (InputStream input = Config.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties not found");
            }
            DEFAULTS.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
    }

    private Config() {}

    public static String get(String key) {
        return System.getProperty(key, DEFAULTS.getProperty(key, "")).trim();
    }

    public static boolean flag(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static Duration timeout(String key) {
        long seconds = Long.parseLong(get(key));
        if (seconds <= 0) {
            throw new IllegalArgumentException(key + " must be positive");
        }
        return Duration.ofSeconds(seconds);
    }
}
