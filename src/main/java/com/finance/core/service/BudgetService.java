package com.finance.core.service;

import com.finance.core.model.BudgetResult;
import com.finance.core.model.Category;
import java.math.BigDecimal;

public interface BudgetService {

    BudgetResult set(String login, String category, BigDecimal limit);

    Category clear(String login, String category);
}
