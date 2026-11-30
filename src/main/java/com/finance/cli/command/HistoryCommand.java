package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.cli.Filters;
import com.finance.cli.TableFormatter;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionType;
import java.util.List;
import java.util.Set;

public class HistoryCommand implements Command {

    @Override
    public String name() {
        return "history";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        CommandArgs parsed = CommandArgs.parse(args, Filters.OPTIONS);
        parsed.requirePositional(0, "history [--from ГГГГ-ММ-ДД] [--to ГГГГ-ММ-ДД] [--categories А,Б]");
        StatsFilter filter = Filters.parse(parsed);
        List<Transaction> transactions = context.services().statistics().history(context.session().login(), filter);
        if (transactions.isEmpty()) {
            context.out().println("Нет операций за выбранный период или по выбранным категориям.");
            return;
        }
        List<List<String>> rows = transactions.stream()
                .map(t -> List.of(t.date().toString(), t.type() == TransactionType.INCOME ? "Доход" : "Расход",
                        t.category(), t.amount().toPlainString(), t.description()))
                .toList();
        context.out().println("Суммы в: " + context.config().currency());
        context.out().print(TableFormatter.render(
                List.of("Дата", "Тип", "Категория", "Сумма", "Примечание"), rows, Set.of(3)));
    }
}
