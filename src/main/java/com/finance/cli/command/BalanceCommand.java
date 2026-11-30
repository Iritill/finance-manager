package com.finance.cli.command;

import com.finance.cli.CommandContext;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.util.Money;
import java.util.List;

public class BalanceCommand implements Command {

    @Override
    public String name() {
        return "balance";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        Summary summary = context.services().statistics().summarize(context.session().login(), StatsFilter.all());
        String currency = context.config().currency();
        context.out().println("Доходы:  " + Money.format(summary.totalIncome(), currency));
        context.out().println("Расходы: " + Money.format(summary.totalExpense(), currency));
        context.out().println("Баланс:  " + Money.format(summary.balance(), currency));
    }
}
