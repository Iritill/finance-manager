package com.finance.cli.command;

import com.finance.core.model.TransactionType;
import java.util.List;

public final class CommandRegistry {

    private CommandRegistry() {
    }

    public static List<Command> defaults() {
        return List.of(
                new HelpCommand(),
                new RegisterCommand(),
                new LoginCommand(),
                new LogoutCommand(),
                new TransactionCommand(TransactionType.INCOME),
                new TransactionCommand(TransactionType.EXPENSE),
                new CategoryCommand(),
                new BudgetCommand(),
                new BalanceCommand(),
                new StatsCommand(),
                new HistoryCommand(),
                new ExportCommand(),
                new ImportCommand());
    }
}
