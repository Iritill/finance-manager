package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.exception.StorageException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.ImportResult;
import com.finance.core.model.ReportFormat;
import com.finance.core.model.TransactionType;
import com.finance.core.model.Wallet;
import com.finance.support.Env;
import com.finance.support.InMemoryReportDao;
import java.math.BigDecimal;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DefaultReportServiceTest {

    private static final String LOGIN = "anna";

    private final InMemoryReportDao reportDao = new InMemoryReportDao();
    private final Env env = Env.inMemory(reportDao);

    @BeforeEach
    void setUp() {
        env.wallets.open(LOGIN);
        env.categories.add(LOGIN, "Еда");
        env.categories.add(LOGIN, "Зарплата");
        env.budgets.set(LOGIN, "Еда", new BigDecimal("1500"));
        env.transactions.add(LOGIN, TransactionType.INCOME, "Зарплата", new BigDecimal("50000"), null, "Аванс, март");
        env.transactions.add(LOGIN, TransactionType.EXPENSE, "Еда", new BigDecimal("99.90"), null, "\"хлеб\"");
    }

    @ParameterizedTest
    @EnumSource(ReportFormat.class)
    void exportThenImportRestoresWallet(ReportFormat format) {
        Path file = Path.of("report." + format.name().toLowerCase());
        Wallet before = env.wallets.get(LOGIN);
        BigDecimal balance = before.balance();
        env.reports.export(LOGIN, file, format);
        env.categories.add(LOGIN, "Лишняя");

        ImportResult result = env.reports.importFrom(LOGIN, file, format);

        Wallet after = env.wallets.get(LOGIN);
        assertEquals(2, result.categories());
        assertEquals(2, result.transactions());
        assertEquals(balance, after.balance());
        assertEquals("Аванс, март", after.transactions().get(0).description());
        assertEquals("\"хлеб\"", after.transactions().get(1).description());
        assertEquals(new BigDecimal("1500.00"), after.requireCategory("Еда").budget());
        assertEquals(LOGIN, after.owner());
    }

    @Test
    void invalidImportLeavesWalletUntouched() {
        Path file = Path.of("broken.json");
        reportDao.write(file, "{\"categories\":[{\"name\":\"Х\"}],\"transactions\":"
                + "[{\"type\":\"INCOME\",\"category\":\"Нет\",\"amount\":\"5\",\"date\":\"2026-01-01\"}]}");

        assertThrows(RuntimeException.class, () -> env.reports.importFrom(LOGIN, file, ReportFormat.JSON));

        assertEquals(2, env.wallets.get(LOGIN).categories().size());
        assertEquals(2, env.wallets.get(LOGIN).transactions().size());
    }

    @Test
    void missingFileIsReported() {
        assertThrows(StorageException.class,
                () -> env.reports.importFrom(LOGIN, Path.of("absent.csv"), ReportFormat.CSV));
    }

    @Test
    void formatIsResolvedFromExtensionOrOption() {
        assertEquals(ReportFormat.CSV, ReportFormat.resolve(null, Path.of("a/b/report.CSV")));
        assertEquals(ReportFormat.JSON, ReportFormat.resolve(null, Path.of("report.json")));
        assertEquals(ReportFormat.JSON, ReportFormat.resolve("json", Path.of("report.txt")));
        assertThrows(ValidationException.class, () -> ReportFormat.resolve(null, Path.of("report.txt")));
        assertThrows(ValidationException.class, () -> ReportFormat.resolve("xml", Path.of("report.xml")));
    }
}
