package com.finance.core.service.impl;

import com.finance.core.config.AppConfig;
import com.finance.core.model.Alert;
import com.finance.core.model.AlertType;
import com.finance.core.model.Category;
import com.finance.core.model.Wallet;
import com.finance.core.service.AlertService;
import com.finance.core.util.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DefaultAlertService implements AlertService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final AppConfig config;

    public DefaultAlertService(AppConfig config) {
        this.config = Objects.requireNonNull(config);
    }

    @Override
    public List<Alert> evaluateCategory(Wallet wallet, String categoryName) {
        List<Alert> alerts = new ArrayList<>();
        Category category = wallet.requireCategory(categoryName);
        if (!category.hasBudget()) {
            return alerts;
        }
        BigDecimal budget = category.budget();
        BigDecimal spent = wallet.expenseOf(category.name());
        if (spent.compareTo(budget) > 0) {
            alerts.add(new Alert(AlertType.BUDGET_EXCEEDED, "Превышен бюджет категории \"" + category.name()
                    + "\": потрачено " + money(spent) + " из " + money(budget)
                    + ", перерасход " + money(spent.subtract(budget)) + "."));
        } else if (reachedWarning(spent, budget)) {
            BigDecimal percent = spent.multiply(HUNDRED).divide(budget, 0, RoundingMode.DOWN);
            alerts.add(new Alert(AlertType.BUDGET_WARNING, "Израсходовано " + percent + "% бюджета категории \""
                    + category.name() + "\": " + money(spent) + " из " + money(budget)
                    + ", осталось " + money(budget.subtract(spent)) + "."));
        }
        return alerts;
    }

    @Override
    public List<Alert> evaluateBalance(Wallet wallet) {
        List<Alert> alerts = new ArrayList<>();
        BigDecimal balance = wallet.balance();
        if (balance.signum() < 0) {
            alerts.add(new Alert(AlertType.NEGATIVE_BALANCE,
                    "Расходы превышают доходы: баланс " + money(balance) + "."));
        } else if (balance.signum() == 0 && !wallet.transactions().isEmpty()) {
            alerts.add(new Alert(AlertType.ZERO_BALANCE, "Баланс кошелька равен нулю."));
        }
        return alerts;
    }

    private boolean reachedWarning(BigDecimal spent, BigDecimal budget) {
        BigDecimal threshold = budget.multiply(BigDecimal.valueOf(config.budgetWarnPercent()));
        return spent.multiply(HUNDRED).compareTo(threshold) >= 0;
    }

    private String money(BigDecimal value) {
        return Money.format(value, config.currency());
    }
}
