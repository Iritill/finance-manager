package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.cli.Filters;
import com.finance.cli.Formatter;
import com.finance.cli.TableFormatter;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.util.Money;
import java.util.List;
import java.util.Set;

public class StatsCommand implements Command {

    @Override
    public String name() {
        return "stats";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        CommandArgs parsed = CommandArgs.parse(args, Filters.OPTIONS);
        parsed.requirePositional(0, "stats [--from ГГГГ-ММ-ДД] [--to ГГГГ-ММ-ДД] [--categories А,Б]");
        StatsFilter filter = Filters.parse(parsed);
        Summary summary = context.services().statistics().summarize(context.session().login(), filter);
        String currency = context.config().currency();
        if (summary.isEmpty()) {
            context.out().println("Нет операций за выбранный период или по выбранным категориям.");
        }
        context.out().println("Доходы:  " + Money.format(summary.totalIncome(), currency));
        context.out().println("Расходы: " + Money.format(summary.totalExpense(), currency));
        context.out().println("Баланс:  " + Money.format(summary.balance(), currency));
        if (summary.categories().isEmpty()) {
            return;
        }
        List<List<String>> rows = summary.categories().stream()
                .map(s -> List.of(s.category(), Formatter.amount(s.income()), Formatter.amount(s.expense()),
                        Formatter.amount(s.budget()), Formatter.amount(s.remaining())))
                .toList();
        context.out().println();
        context.out().println("Суммы в: " + currency);
        context.out().print(TableFormatter.render(
                List.of("Категория", "Доходы", "Расходы", "Бюджет", "Остаток бюджета"), rows, Set.of(1, 2, 3, 4)));
    }
}
