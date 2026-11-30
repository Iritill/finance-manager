package com.finance.core.model;

import java.math.BigDecimal;

public record Category(String name, BigDecimal budget) {

    public boolean hasBudget() {
        return budget != null;
    }
}
