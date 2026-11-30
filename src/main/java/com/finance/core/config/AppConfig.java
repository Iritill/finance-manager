package com.finance.core.config;

import java.nio.file.Path;
import java.util.Objects;

public record AppConfig(Path dataDir, int minPasswordLength, int budgetWarnPercent, String currency) {

    public AppConfig {
        Objects.requireNonNull(dataDir, "dataDir");
        Objects.requireNonNull(currency, "currency");
        if (minPasswordLength < 1 || minPasswordLength > 64) {
            throw new IllegalArgumentException("min-password-length должен быть в диапазоне 1..64");
        }
        if (budgetWarnPercent < 1 || budgetWarnPercent > 99) {
            throw new IllegalArgumentException("budget-warn-percent должен быть в диапазоне 1..99");
        }
        if (currency.isBlank()) {
            throw new IllegalArgumentException("currency не должна быть пустой");
        }
    }
}
