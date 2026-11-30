package com.finance.cli.command;

import com.finance.cli.CommandContext;
import java.util.List;

public class HelpCommand implements Command {

    private static final String TEXT = String.join("\n",
            "Команды:",
            "  register <логин> <пароль>                         создать пользователя и войти",
            "  login <логин> <пароль>                            войти (кошелёк загружается с диска)",
            "  logout                                            выйти (кошелёк сохраняется)",
            "  income <сумма> <категория> [--date Д] [--note Т]  добавить доход",
            "  expense <сумма> <категория> [--date Д] [--note Т] добавить расход",
            "  category add|rename|delete|list ...               управление категориями",
            "  budget set <категория> <сумма>                    задать бюджет категории",
            "  budget clear <категория>                          убрать бюджет",
            "  budget list                                       бюджеты и остатки",
            "  balance                                           доходы, расходы, баланс",
            "  stats [--from Д] [--to Д] [--categories А,Б]      сводка по категориям",
            "  history [--from Д] [--to Д] [--categories А,Б]    список операций",
            "  export <файл> [--format json|csv]                 выгрузить кошелёк",
            "  import <файл> [--format json|csv]                 загрузить кошелёк (заменяет текущие данные)",
            "  help, exit                                        справка, выход",
            "Д - дата ГГГГ-ММ-ДД, названия с пробелами берите в кавычки.",
            "Примеры:",
            "  register anna secret1",
            "  category add Еда",
            "  income 50000 Зарплата --note \"Аванс\"",
            "  budget set Еда 15000",
            "  expense 1200.50 Еда --date 2026-03-15",
            "  stats --from 2026-03-01 --to 2026-03-31 --categories Еда,Транспорт");

    @Override
    public String name() {
        return "help";
    }

    @Override
    public boolean requiresLogin() {
        return false;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        context.out().println(TEXT);
    }
}
