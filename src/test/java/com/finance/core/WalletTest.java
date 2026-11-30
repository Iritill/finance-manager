package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.ConflictException;
import com.finance.core.exception.NotFoundException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.CategorySnapshot;
import com.finance.core.model.Transaction;
import com.finance.core.model.TransactionSnapshot;
import com.finance.core.model.TransactionType;
import com.finance.core.model.Wallet;
import com.finance.core.model.WalletSnapshot;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WalletTest {

    private static final LocalDate DATE = LocalDate.parse("2026-03-10");

    private Wallet wallet;

    @BeforeEach
    void setUp() {
        wallet = new Wallet("anna");
        wallet.addCategory("Еда");
        wallet.addCategory("Зарплата");
    }

    private BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Test
    void duplicateCategoryIsRejectedIgnoringCaseAndSpaces() {
        assertThrows(ConflictException.class, () -> wallet.addCategory("еда"));
        assertThrows(ConflictException.class, () -> wallet.addCategory("  ЕДА "));
        assertEquals(2, wallet.categories().size());
    }

    @Test
    void invalidCategoryNamesAreRejected() {
        assertThrows(ValidationException.class, () -> wallet.addCategory(" "));
        assertThrows(ValidationException.class, () -> wallet.addCategory(null));
        assertThrows(ValidationException.class, () -> wallet.addCategory("a,b"));
        assertThrows(ValidationException.class, () -> wallet.addCategory("x".repeat(41)));
    }

    @Test
    void renameKeepsBudgetAndUpdatesTransactions() {
        wallet.setBudget("Еда", amount("1000"));
        wallet.addTransaction(TransactionType.EXPENSE, "еда", amount("100"), DATE, "");

        wallet.renameCategory("Еда", "Продукты");

        assertEquals("Продукты", wallet.requireCategory("продукты").name());
        assertEquals(amount("1000.00"), wallet.requireCategory("Продукты").budget());
        assertEquals("Продукты", wallet.transactions().get(0).category());
        assertThrows(NotFoundException.class, () -> wallet.requireCategory("Еда"));
    }

    @Test
    void renameToExistingCategoryFails() {
        assertThrows(ConflictException.class, () -> wallet.renameCategory("Еда", "зарплата"));
    }

    @Test
    void categoryWithTransactionsCannotBeRemoved() {
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", amount("10"), DATE, "");

        assertThrows(ConflictException.class, () -> wallet.removeCategory("Еда"));
        wallet.removeCategory("Зарплата");

        assertEquals(1, wallet.categories().size());
    }

    @Test
    void unknownCategoryIsReported() {
        NotFoundException e = assertThrows(NotFoundException.class,
                () -> wallet.addTransaction(TransactionType.INCOME, "Подарки", amount("10"), DATE, ""));
        assertTrue(e.getMessage().contains("Подарки"));
    }

    @Test
    void totalsAndBalanceAreComputed() {
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", amount("50000"), DATE, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", amount("1200.50"), DATE, "обед");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", amount("799.50"), DATE, "");

        assertEquals(amount("50000.00"), wallet.totalIncome());
        assertEquals(amount("2000.00"), wallet.totalExpense());
        assertEquals(amount("48000.00"), wallet.balance());
        assertEquals(amount("2000.00"), wallet.expenseOf("Еда"));
        assertEquals(amount("0.00"), wallet.expenseOf("Зарплата"));
    }

    @Test
    void invalidTransactionsAreRejected() {
        assertThrows(ValidationException.class,
                () -> wallet.addTransaction(TransactionType.INCOME, "Зарплата", amount("0"), DATE, ""));
        assertThrows(ValidationException.class,
                () -> wallet.addTransaction(TransactionType.INCOME, "Зарплата", amount("-1"), DATE, ""));
        assertThrows(ValidationException.class,
                () -> wallet.addTransaction(TransactionType.INCOME, "Зарплата", amount("1.001"), DATE, ""));
        assertThrows(ValidationException.class,
                () -> wallet.addTransaction(TransactionType.INCOME, "Зарплата", amount("1"), DATE, "a\nb"));
        assertTrue(wallet.transactions().isEmpty());
    }

    @Test
    void budgetCanBeSetAndCleared() {
        wallet.setBudget("Еда", amount("500"));
        assertTrue(wallet.requireCategory("Еда").hasBudget());

        wallet.clearBudget("Еда");

        assertFalse(wallet.requireCategory("Еда").hasBudget());
        assertThrows(ValidationException.class, () -> wallet.clearBudget("Еда"));
        assertThrows(ValidationException.class, () -> wallet.setBudget("Еда", amount("0")));
    }

    @Test
    void snapshotRoundTripPreservesEverything() {
        wallet.setBudget("Еда", amount("1500"));
        Transaction saved = wallet.addTransaction(TransactionType.EXPENSE, "Еда", amount("99.90"), DATE, "хлеб");

        Wallet restored = Wallet.fromSnapshot(wallet.toSnapshot());

        assertEquals(wallet.categories(), restored.categories());
        assertEquals(List.of(saved), restored.transactions());
    }

    @Test
    void invalidSnapshotsAreRejected() {
        TransactionSnapshot unknownCategory =
                new TransactionSnapshot(null, "INCOME", "Нет", "10", "2026-01-01", "");
        TransactionSnapshot badAmount =
                new TransactionSnapshot(null, "INCOME", "Еда", "abc", "2026-01-01", "");
        TransactionSnapshot badDate =
                new TransactionSnapshot(null, "INCOME", "Еда", "10", "01.01.2026", "");
        TransactionSnapshot badType =
                new TransactionSnapshot(null, "GIFT", "Еда", "10", "2026-01-01", "");
        List<CategorySnapshot> categories = List.of(new CategorySnapshot("Еда", null));

        assertThrows(NotFoundException.class, () -> Wallet.fromSnapshot(
                new WalletSnapshot("a", categories, List.of(unknownCategory))));
        for (TransactionSnapshot bad : List.of(badAmount, badDate, badType)) {
            assertThrows(ValidationException.class, () -> Wallet.fromSnapshot(
                    new WalletSnapshot("a", categories, List.of(bad))));
        }
        assertThrows(ConflictException.class, () -> Wallet.fromSnapshot(new WalletSnapshot("a",
                List.of(new CategorySnapshot("Еда", null), new CategorySnapshot("еда", null)), List.of())));
    }
}
