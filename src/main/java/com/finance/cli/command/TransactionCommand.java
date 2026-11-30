package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.cli.Formatter;
import com.finance.core.model.TransactionResult;
import com.finance.core.model.TransactionType;
import com.finance.core.util.Dates;
import com.finance.core.util.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class TransactionCommand implements Command {

    private final TransactionType type;

    public TransactionCommand(TransactionType type) {
        this.type = type;
    }

    @Override
    public String name() {
        return type == TransactionType.INCOME ? "income" : "expense";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        String usage = name() + " <сумма> <категория> [--date ГГГГ-ММ-ДД] [--note текст]";
        CommandArgs parsed = CommandArgs.parse(args, Set.of("date", "note"));
        parsed.requirePositional(2, usage);
        BigDecimal amount = Money.parse(parsed.positional(0));
        LocalDate date = parsed.option("date") == null ? null : Dates.parse(parsed.option("date"));
        TransactionResult result = context.services().transactions().add(
                context.session().login(), type, parsed.positional(1), amount, date, parsed.option("note"));
        String title = type == TransactionType.INCOME ? "Доход добавлен" : "Расход добавлен";
        context.out().println(title + ": " + Money.format(result.transaction().amount(), context.config().currency())
                + ", категория \"" + result.transaction().category() + "\", дата " + result.transaction().date() + ".");
        Formatter.printAlerts(context.out(), result.alerts());
    }
}
