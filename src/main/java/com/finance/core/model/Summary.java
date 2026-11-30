package com.finance.core.model;

import java.math.BigDecimal;
import java.util.List;

public record Summary(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        int transactionCount,
        List<CategoryStat> categories) {

    public boolean isEmpty() {
        return transactionCount == 0;
    }
}
