package com.finance.core.service.impl;

import com.finance.core.model.Alert;
import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionResult;
import com.finance.core.model.TransactionType;
import com.finance.core.model.Wallet;
import com.finance.core.service.AlertService;
import com.finance.core.service.TransactionService;
import com.finance.core.service.WalletService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DefaultTransactionService implements TransactionService {

    private final WalletService walletService;
    private final AlertService alertService;
    private final Clock clock;

    public DefaultTransactionService(WalletService walletService, AlertService alertService, Clock clock) {
        this.walletService = Objects.requireNonNull(walletService);
        this.alertService = Objects.requireNonNull(alertService);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public TransactionResult add(
            String login,
            TransactionType type,
            String category,
            BigDecimal amount,
            LocalDate date,
            String description) {
        Wallet wallet = walletService.get(login);
        LocalDate effectiveDate = date == null ? LocalDate.now(clock) : date;
        Transaction transaction = wallet.addTransaction(type, category, amount, effectiveDate, description);
        walletService.save(login);
        List<Alert> alerts = new ArrayList<>();
        if (type == TransactionType.EXPENSE) {
            alerts.addAll(alertService.evaluateCategory(wallet, transaction.category()));
        }
        alerts.addAll(alertService.evaluateBalance(wallet));
        return new TransactionResult(transaction, alerts);
    }
}
