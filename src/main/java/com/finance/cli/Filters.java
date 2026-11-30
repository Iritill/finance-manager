package com.finance.cli;

import com.finance.core.model.StatsFilter;
import com.finance.core.util.Dates;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Filters {

    public static final Set<String> OPTIONS = Set.of("from", "to", "categories");

    private Filters() {
    }

    public static StatsFilter parse(CommandArgs args) {
        String from = args.option("from");
        String to = args.option("to");
        Set<String> categories = new LinkedHashSet<>();
        String raw = args.option("categories");
        if (raw != null) {
            Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(categories::add);
        }
        return new StatsFilter(
                from == null ? null : Dates.parse(from),
                to == null ? null : Dates.parse(to),
                categories);
    }
}
