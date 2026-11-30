package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.NotFoundException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.Alert;
import com.finance.core.model.AlertType;
import com.finance.core.model.TransactionResult;
import com.finance.core.model.TransactionType;
import com.finance.support.Env;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultTransactionServiceTest {

    private static final String LOGIN = "anna";

    private final Env env = Env.inMemory();

    @BeforeEach
    void setUp() {
        env.wallets.open(LOGIN);
        env.categories.add(LOGIN, "Еда");
        env.categories.add(LOGIN, "Зарплата");
        env.budgets.set(LOGIN, "Еда", new BigDecimal("1000"));
    }

    private TransactionResult income(String amount) {
        return env.transactions.add(LOGIN, TransactionType.INCOME, "Зарплата", new BigDecimal(amount), null, null);
    }

    private TransactionResult expense(String amount) {
        return env.transactions.add(LOGIN, TransactionType.EXPENSE, "Еда", new BigDecimal(amount), null, null);
    }

    private List<AlertType> types(TransactionResult result) {
        return result.alerts().stream().map(Alert::type).toList();
    }

    @Test
    void defaultDateIsToday() {
        assertEquals(Env.TODAY, income("100").transaction().date());
    }

    @Test
    void explicitDateAndDescriptionAreKept() {
        TransactionResult result = env.transactions.add(LOGIN, TransactionType.INCOME, "Зарплата",
                new BigDecimal("100"), Env.TODAY.minusDays(3), "  аванс ");

        assertEquals(Env.TODAY.minusDays(3), result.transaction().date());
        assertEquals("аванс", result.transaction().description());
    }

    @Test
    void unknownCategoryAndBadAmountAreRejected() {
        assertThrows(NotFoundException.class, () -> env.transactions.add(
                LOGIN, TransactionType.EXPENSE, "Космос", new BigDecimal("5"), null, null));
        assertThrows(ValidationException.class, () -> env.transactions.add(
                LOGIN, TransactionType.EXPENSE, "Еда", new BigDecimal("-5"), null, null));
    }

    @Test
    void noAlertsWhenSpendingIsLowAndBalanceIsPositive() {
        income("10000");

        assertTrue(expense("500").alerts().isEmpty());
    }

    @Test
    void warningAtEightyPercentOfBudget() {
        income("10000");

        assertEquals(List.of(AlertType.BUDGET_WARNING), types(expense("800")));
    }

    @Test
    void exceededBudgetIsReportedWithOverspend() {
        income("10000");
        expense("900");

        TransactionResult result = expense("200");

        assertEquals(List.of(AlertType.BUDGET_EXCEEDED), types(result));
        assertTrue(result.alerts().get(0).message().contains("100.00"));
    }

    @Test
    void negativeBalanceIsReported() {
        income("100");

        assertEquals(List.of(AlertType.NEGATIVE_BALANCE), types(expense("150")));
    }

    @Test
    void zeroBalanceIsReported() {
        income("500");

        assertEquals(List.of(AlertType.ZERO_BALANCE), types(expense("500")));
    }

    @Test
    void incomeDoesNotProduceBudgetAlerts() {
        assertTrue(types(income("100")).isEmpty());
    }
}
