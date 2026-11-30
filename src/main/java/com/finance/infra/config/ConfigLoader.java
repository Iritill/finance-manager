package com.finance.infra.config;

import com.finance.core.config.AppConfig;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigLoader {

    private static final String DEFAULT_RESOURCE = "/app.properties";

    private ConfigLoader() {
    }

    public static AppConfig load(Path externalFile) throws IOException {
        Properties defaults = new Properties();
        try (InputStream in = ConfigLoader.class.getResourceAsStream(DEFAULT_RESOURCE)) {
            if (in == null) {
                throw new IOException("Не найден ресурс " + DEFAULT_RESOURCE);
            }
            defaults.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        Properties props = new Properties(defaults);
        if (externalFile != null) {
            try (Reader reader = Files.newBufferedReader(externalFile, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
        }
        return new AppConfig(
                Path.of(text(props, "finance.data-dir")),
                integer(props, "finance.min-password-length"),
                integer(props, "finance.budget-warn-percent"),
                text(props, "finance.currency"));
    }

    private static String text(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не задан параметр " + key);
        }
        return value.trim();
    }

    private static int integer(Properties props, String key) {
        String value = text(props, key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр " + key + " должен быть целым числом, а не \"" + value + "\"");
        }
    }
}
