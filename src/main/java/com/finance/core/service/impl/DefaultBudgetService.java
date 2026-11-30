package com.finance.core.service.impl;

import com.finance.core.model.BudgetResult;
import com.finance.core.model.Category;
import com.finance.core.model.Wallet;
import com.finance.core.service.AlertService;
import com.finance.core.service.BudgetService;
import com.finance.core.service.WalletService;
import java.math.BigDecimal;
import java.util.Objects;

public class DefaultBudgetService implements BudgetService {

    private final WalletService walletService;
    private final AlertService alertService;

    public DefaultBudgetService(WalletService walletService, AlertService alertService) {
        this.walletService = Objects.requireNonNull(walletService);
        this.alertService = Objects.requireNonNull(alertService);
    }

    @Override
    public BudgetResult set(String login, String category, BigDecimal limit) {
        Wallet wallet = walletService.get(login);
        Category updated = wallet.setBudget(category, limit);
        walletService.save(login);
        return new BudgetResult(updated, alertService.evaluateCategory(wallet, updated.name()));
    }

    @Override
    public Category clear(String login, String category) {
        Category updated = walletService.get(login).clearBudget(category);
        walletService.save(login);
        return updated;
    }
}
