package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.ConflictException;
import com.finance.core.exception.NotFoundException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.AlertType;
import com.finance.core.model.BudgetResult;
import com.finance.core.model.TransactionType;
import com.finance.support.Env;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultBudgetAndCategoryServiceTest {

    private static final String LOGIN = "anna";

    private final Env env = Env.inMemory();

    @BeforeEach
    void setUp() {
        env.wallets.open(LOGIN);
        env.categories.add(LOGIN, "Еда");
    }

    @Test
    void budgetIsStoredAndNormalized() {
        BudgetResult result = env.budgets.set(LOGIN, "еда", new BigDecimal("15000"));

        assertEquals(new BigDecimal("15000.00"), result.category().budget());
        assertTrue(result.alerts().isEmpty());
    }

    @Test
    void loweringBudgetBelowSpendingRaisesAlert() {
        env.transactions.add(LOGIN, TransactionType.EXPENSE, "Еда", new BigDecimal("700"), null, null);

        BudgetResult result = env.budgets.set(LOGIN, "Еда", new BigDecimal("500"));

        assertEquals(AlertType.BUDGET_EXCEEDED, result.alerts().get(0).type());
    }

    @Test
    void invalidBudgetOperationsAreRejected() {
        assertThrows(NotFoundException.class, () -> env.budgets.set(LOGIN, "Нет", new BigDecimal("10")));
        assertThrows(ValidationException.class, () -> env.budgets.set(LOGIN, "Еда", BigDecimal.ZERO));
        assertThrows(ValidationException.class, () -> env.budgets.clear(LOGIN, "Еда"));
    }

    @Test
    void clearedBudgetNoLongerProducesAlerts() {
        env.budgets.set(LOGIN, "Еда", new BigDecimal("100"));
        env.budgets.clear(LOGIN, "Еда");

        assertTrue(env.categories.list(LOGIN).get(0).budget() == null);
    }

    @Test
    void categoryLifecycleThroughService() {
        env.categories.add(LOGIN, "Дом");
        env.categories.rename(LOGIN, "Дом", "Жильё");

        assertEquals("Жильё", env.categories.list(LOGIN).get(1).name());
        assertThrows(ConflictException.class, () -> env.categories.add(LOGIN, "жильё"));

        env.categories.remove(LOGIN, "Жильё");

        assertEquals(1, env.categories.list(LOGIN).size());
        assertThrows(NotFoundException.class, () -> env.categories.remove(LOGIN, "Жильё"));
    }
}
