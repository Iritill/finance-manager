package com.finance.cli;

import com.finance.core.model.Alert;
import com.finance.core.model.AlertType;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

public final class Formatter {

    private Formatter() {
    }

    public static String amount(BigDecimal value) {
        return value == null ? "-" : value.toPlainString();
    }

    public static void printAlerts(PrintStream out, List<Alert> alerts) {
        for (Alert alert : alerts) {
            out.println("[" + label(alert.type()) + "] " + alert.message());
        }
    }

    private static String label(AlertType type) {
        return switch (type) {
            case BUDGET_EXCEEDED -> "ПЕРЕРАСХОД";
            case BUDGET_WARNING -> "ВНИМАНИЕ";
            case NEGATIVE_BALANCE -> "ОТРИЦАТЕЛЬНЫЙ БАЛАНС";
            case ZERO_BALANCE -> "НУЛЕВОЙ БАЛАНС";
        };
    }
}
