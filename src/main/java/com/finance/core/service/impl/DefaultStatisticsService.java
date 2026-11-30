package com.finance.core.service.impl;

import com.finance.core.exception.ValidationException;
import com.finance.core.model.Category;
import com.finance.core.model.CategoryStat;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionType;
import com.finance.core.model.Wallet;
import com.finance.core.service.StatisticsService;
import com.finance.core.service.WalletService;
import com.finance.core.util.Money;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public class DefaultStatisticsService implements StatisticsService {

    private final WalletService walletService;

    public DefaultStatisticsService(WalletService walletService) {
        this.walletService = Objects.requireNonNull(walletService);
    }

    @Override
    public Summary summarize(String login, StatsFilter filter) {
        Wallet wallet = walletService.get(login);
        Set<String> names = resolveCategories(wallet, filter);
        List<Transaction> selected = select(wallet, filter, names);
        BigDecimal income = total(selected.stream(), TransactionType.INCOME);
        BigDecimal expense = total(selected.stream(), TransactionType.EXPENSE);
        List<CategoryStat> rows = wallet.categories().stream()
                .filter(category -> names.isEmpty() || names.contains(category.name()))
                .map(category -> stat(category, selected))
                .toList();
        return new Summary(income, expense, income.subtract(expense), selected.size(), rows);
    }

    @Override
    public List<Transaction> history(String login, StatsFilter filter) {
        Wallet wallet = walletService.get(login);
        Set<String> names = resolveCategories(wallet, filter);
        return select(wallet, filter, names).stream()
                .sorted(Comparator.comparing(Transaction::date))
                .toList();
    }

    private CategoryStat stat(Category category, List<Transaction> selected) {
        List<Transaction> own = selected.stream().filter(t -> t.category().equals(category.name())).toList();
        BigDecimal income = total(own.stream(), TransactionType.INCOME);
        BigDecimal expense = total(own.stream(), TransactionType.EXPENSE);
        BigDecimal remaining = category.hasBudget() ? category.budget().subtract(expense) : null;
        return new CategoryStat(category.name(), income, expense, category.budget(), remaining);
    }

    private Set<String> resolveCategories(Wallet wallet, StatsFilter filter) {
        if (filter.from() != null && filter.to() != null && filter.from().isAfter(filter.to())) {
            throw new ValidationException("Начало периода не может быть позже его конца.");
        }
        Set<String> names = new LinkedHashSet<>();
        for (String requested : filter.categories()) {
            names.add(wallet.requireCategory(requested).name());
        }
        return names;
    }

    private List<Transaction> select(Wallet wallet, StatsFilter filter, Set<String> names) {
        return wallet.transactions().stream()
                .filter(t -> filter.from() == null || !t.date().isBefore(filter.from()))
                .filter(t -> filter.to() == null || !t.date().isAfter(filter.to()))
                .filter(t -> names.isEmpty() || names.contains(t.category()))
                .toList();
    }

    private BigDecimal total(Stream<Transaction> stream, TransactionType type) {
        return stream.filter(t -> t.type() == type).map(Transaction::amount).reduce(Money.zero(), BigDecimal::add);
    }
}
