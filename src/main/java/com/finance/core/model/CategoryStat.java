package com.finance.core.model;

import java.math.BigDecimal;

public record CategoryStat(
        String category,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal budget,
        BigDecimal remaining) {

    public boolean hasBudget() {
        return budget != null;
    }
}
