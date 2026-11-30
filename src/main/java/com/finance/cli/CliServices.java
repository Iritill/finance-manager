package com.finance.cli;

import com.finance.core.service.AuthService;
import com.finance.core.service.BudgetService;
import com.finance.core.service.CategoryService;
import com.finance.core.service.ReportService;
import com.finance.core.service.StatisticsService;
import com.finance.core.service.TransactionService;
import com.finance.core.service.WalletService;

public record CliServices(
        AuthService auth,
        WalletService wallets,
        CategoryService categories,
        BudgetService budgets,
        TransactionService transactions,
        StatisticsService statistics,
        ReportService reports) {
}
