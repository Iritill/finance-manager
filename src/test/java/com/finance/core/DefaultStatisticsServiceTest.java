package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.NotFoundException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.CategoryStat;
import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionType;
import com.finance.support.Env;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultStatisticsServiceTest {

    private static final String LOGIN = "anna";

    private final Env env = Env.inMemory();

    @BeforeEach
    void setUp() {
        env.wallets.open(LOGIN);
        env.categories.add(LOGIN, "Еда");
        env.categories.add(LOGIN, "Транспорт");
        env.categories.add(LOGIN, "Зарплата");
        env.budgets.set(LOGIN, "Еда", new BigDecimal("1000"));
        add(TransactionType.INCOME, "Зарплата", "50000", "2026-03-01");
        add(TransactionType.EXPENSE, "Еда", "300", "2026-03-05");
        add(TransactionType.EXPENSE, "Еда", "200", "2026-04-05");
        add(TransactionType.EXPENSE, "Транспорт", "100", "2026-04-10");
    }

    private void add(TransactionType type, String category, String amount, String date) {
        env.transactions.add(LOGIN, type, category, new BigDecimal(amount), LocalDate.parse(date), null);
    }

    private CategoryStat row(Summary summary, String category) {
        return summary.categories().stream().filter(c -> c.category().equals(category)).findFirst().orElseThrow();
    }

    @Test
    void summaryWithoutFilterCoversEverything() {
        Summary summary = env.statistics.summarize(LOGIN, StatsFilter.all());

        assertEquals(new BigDecimal("50000.00"), summary.totalIncome());
        assertEquals(new BigDecimal("600.00"), summary.totalExpense());
        assertEquals(new BigDecimal("49400.00"), summary.balance());
        assertEquals(4, summary.transactionCount());
        assertEquals(new BigDecimal("500.00"), row(summary, "Еда").expense());
        assertEquals(new BigDecimal("500.00"), row(summary, "Еда").remaining());
        assertTrue(!row(summary, "Транспорт").hasBudget());
    }

    @Test
    void periodFilterLimitsTransactionsAndRemainingBudget() {
        StatsFilter march = new StatsFilter(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"), Set.of());

        Summary summary = env.statistics.summarize(LOGIN, march);

        assertEquals(new BigDecimal("300.00"), summary.totalExpense());
        assertEquals(new BigDecimal("700.00"), row(summary, "Еда").remaining());
        assertEquals(2, summary.transactionCount());
    }

    @Test
    void multipleCategoriesCanBeSelectedIgnoringCase() {
        StatsFilter filter = new StatsFilter(null, null, Set.of("еда", "ТРАНСПОРТ"));

        Summary summary = env.statistics.summarize(LOGIN, filter);

        assertEquals(2, summary.categories().size());
        assertEquals(new BigDecimal("600.00"), summary.totalExpense());
        assertEquals(new BigDecimal("0.00"), summary.totalIncome());
    }

    @Test
    void unknownCategoryAndReversedPeriodAreRejected() {
        assertThrows(NotFoundException.class,
                () -> env.statistics.summarize(LOGIN, new StatsFilter(null, null, Set.of("Космос"))));
        assertThrows(ValidationException.class, () -> env.statistics.summarize(LOGIN,
                new StatsFilter(LocalDate.parse("2026-05-01"), LocalDate.parse("2026-04-01"), Set.of())));
    }

    @Test
    void emptySelectionIsReportedAsEmpty() {
        StatsFilter future = new StatsFilter(LocalDate.parse("2030-01-01"), null, Set.of());

        Summary summary = env.statistics.summarize(LOGIN, future);

        assertTrue(summary.isEmpty());
        assertEquals(new BigDecimal("0.00"), summary.balance());
    }

    @Test
    void historyIsSortedByDateAndFiltered() {
        List<Transaction> all = env.statistics.history(LOGIN, StatsFilter.all());
        List<Transaction> food = env.statistics.history(LOGIN, new StatsFilter(null, null, Set.of("Еда")));

        assertEquals(LocalDate.parse("2026-03-01"), all.get(0).date());
        assertEquals(LocalDate.parse("2026-04-10"), all.get(3).date());
        assertEquals(2, food.size());
    }
}
