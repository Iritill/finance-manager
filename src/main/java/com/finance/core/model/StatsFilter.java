package com.finance.core.model;

import java.time.LocalDate;
import java.util.Set;

public record StatsFilter(LocalDate from, LocalDate to, Set<String> categories) {

    public StatsFilter {
        categories = categories == null ? Set.of() : Set.copyOf(categories);
    }

    public static StatsFilter all() {
        return new StatsFilter(null, null, Set.of());
    }
}
