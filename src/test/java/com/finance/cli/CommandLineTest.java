package com.finance.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.exception.ValidationException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CommandLineTest {

    @Test
    void splitsOnWhitespaceAndHonorsQuotes() {
        assertEquals(List.of("income", "100", "Дорогая еда", "--note", "a b"),
                CommandLine.tokenize("  income 100 \"Дорогая еда\"  --note \"a b\" "));
        assertEquals(List.of(), CommandLine.tokenize("   "));
        assertEquals(List.of("a", ""), CommandLine.tokenize("a \"\""));
    }

    @Test
    void unbalancedQuotesAreRejected() {
        assertThrows(ValidationException.class, () -> CommandLine.tokenize("income \"abc"));
    }

    @Test
    void argsSeparatePositionalFromOptions() {
        CommandArgs args = CommandArgs.parse(List.of("100", "Еда", "--date", "2026-01-01"), Set.of("date"));

        assertEquals(List.of("100", "Еда"), args.positional());
        assertEquals("2026-01-01", args.option("date"));
    }

    @Test
    void unknownOptionAndMissingValueAreRejected() {
        assertThrows(ValidationException.class, () -> CommandArgs.parse(List.of("--x", "1"), Set.of("date")));
        assertThrows(ValidationException.class, () -> CommandArgs.parse(List.of("--date"), Set.of("date")));
        assertThrows(ValidationException.class,
                () -> CommandArgs.parse(List.of("a"), Set.of()).requirePositional(2, "usage"));
    }
}
