package com.finance.core.model;

import java.util.List;

public record BudgetResult(Category category, List<Alert> alerts) {
}
