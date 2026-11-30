package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.cli.Formatter;
import com.finance.cli.TableFormatter;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.Category;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CategoryCommand implements Command {

    private static final String USAGE = "category add <название> | category rename <старое> <новое> "
            + "| category delete <название> | category list";

    @Override
    public String name() {
        return "category";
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
            case "add" -> {
                rest.requirePositional(1, "category add <название>");
                Category added = context.services().categories().add(login, rest.positional(0));
                context.out().println("Категория \"" + added.name() + "\" добавлена.");
            }
            case "rename" -> {
                rest.requirePositional(2, "category rename <старое> <новое>");
                Category renamed = context.services().categories()
                        .rename(login, rest.positional(0), rest.positional(1));
                context.out().println("Категория переименована в \"" + renamed.name() + "\".");
            }
            case "delete" -> {
                rest.requirePositional(1, "category delete <название>");
                Category removed = context.services().categories().remove(login, rest.positional(0));
                context.out().println("Категория \"" + removed.name() + "\" удалена.");
            }
            case "list" -> printList(login, context);
            default -> throw new ValidationException("Неизвестная подкоманда. Использование: " + USAGE);
        }
    }

    private void printList(String login, CommandContext context) {
        List<Category> categories = context.services().categories().list(login);
        if (categories.isEmpty()) {
            context.out().println("Категорий пока нет. Добавьте: category add <название>.");
            return;
        }
        List<List<String>> rows = categories.stream()
                .map(c -> List.of(c.name(), Formatter.amount(c.budget())))
                .toList();
        context.out().print(TableFormatter.render(List.of("Категория", "Бюджет"), rows, Set.of(1)));
    }
}
