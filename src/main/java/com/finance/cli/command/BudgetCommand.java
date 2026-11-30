package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.cli.Formatter;
import com.finance.cli.TableFormatter;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.BudgetResult;
import com.finance.core.model.Category;
import com.finance.core.model.CategoryStat;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.util.Money;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BudgetCommand implements Command {

    private static final String USAGE =
            "budget set <категория> <сумма> | budget clear <категория> | budget list";

    @Override
    public String name() {
        return "budget";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        if (args.isEmpty()) {
            throw new ValidationException("Использование: " + USAGE);
        }
        String login = context.session().login();
        CommandArgs rest = CommandArgs.parse(args.subList(1, args.size()), Set.of());
        switch (args.get(0).toLowerCase(Locale.ROOT)) {
            case "set" -> {
                rest.requirePositional(2, "budget set <категория> <сумма>");
                BudgetResult result = context.services().budgets()
                        .set(login, rest.positional(0), Money.parse(rest.positional(1)));
                context.out().println("Бюджет категории \"" + result.category().name() + "\": "
                        + Money.format(result.category().budget(), context.config().currency()) + ".");
                Formatter.printAlerts(context.out(), result.alerts());
            }
            case "clear" -> {
                rest.requirePositional(1, "budget clear <категория>");
                Category cleared = context.services().budgets().clear(login, rest.positional(0));
                context.out().println("Бюджет категории \"" + cleared.name() + "\" убран.");
            }
            case "list" -> printList(login, context);
            default -> throw new ValidationException("Неизвестная подкоманда. Использование: " + USAGE);
        }
    }

    private void printList(String login, CommandContext context) {
        Summary summary = context.services().statistics().summarize(login, StatsFilter.all());
        List<CategoryStat> withBudget = summary.categories().stream().filter(CategoryStat::hasBudget).toList();
        if (withBudget.isEmpty()) {
            context.out().println("Бюджеты не заданы. Задайте: budget set <категория> <сумма>.");
            return;
        }
        List<List<String>> rows = withBudget.stream()
                .map(s -> List.of(s.category(), Formatter.amount(s.budget()), Formatter.amount(s.expense()),
                        Formatter.amount(s.remaining())))
                .toList();
        context.out().println("Суммы в: " + context.config().currency());
        context.out().print(TableFormatter.render(
                List.of("Категория", "Бюджет", "Потрачено", "Остаток"), rows, Set.of(1, 2, 3)));
    }
}
