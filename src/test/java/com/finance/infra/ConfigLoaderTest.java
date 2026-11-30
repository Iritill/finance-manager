package com.finance.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.config.AppConfig;
import com.finance.infra.config.ConfigLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigLoaderTest {

    @TempDir
    Path tmp;

    @Test
    void loadsDefaults() throws IOException {
        AppConfig config = ConfigLoader.load(null);

        assertEquals(Path.of("data"), config.dataDir());
        assertEquals(6, config.minPasswordLength());
        assertEquals(80, config.budgetWarnPercent());
    }

    @Test
    void externalFileOverridesValues() throws IOException {
        Path file = tmp.resolve("custom.properties");
        Files.writeString(file, "finance.budget-warn-percent=50\nfinance.currency=EUR\n", StandardCharsets.UTF_8);

        AppConfig config = ConfigLoader.load(file);

        assertEquals(50, config.budgetWarnPercent());
        assertEquals("EUR", config.currency());
    }

    @Test
    void invalidValuesAreRejected() throws IOException {
        Path bad = tmp.resolve("bad.properties");
        Files.writeString(bad, "finance.min-password-length=abc\n", StandardCharsets.UTF_8);
        Path range = tmp.resolve("range.properties");
        Files.writeString(range, "finance.budget-warn-percent=150\n", StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> ConfigLoader.load(bad));
        assertThrows(IllegalArgumentException.class, () -> ConfigLoader.load(range));
        assertThrows(IOException.class, () -> ConfigLoader.load(tmp.resolve("absent.properties")));
    }
}
