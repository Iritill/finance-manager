package com.finance.support;

import com.finance.cli.CliServices;
import com.finance.core.config.AppConfig;
import com.finance.core.dao.ReportDao;
import com.finance.core.dao.UserDao;
import com.finance.core.dao.WalletDao;
import com.finance.core.security.PasswordHasher;
import com.finance.core.service.AlertService;
import com.finance.core.service.AuthService;
import com.finance.core.service.BudgetService;
import com.finance.core.service.CategoryService;
import com.finance.core.service.ReportService;
import com.finance.core.service.StatisticsService;
import com.finance.core.service.TransactionService;
import com.finance.core.service.WalletService;
import com.finance.core.service.impl.DefaultAlertService;
import com.finance.core.service.impl.DefaultAuthService;
import com.finance.core.service.impl.DefaultBudgetService;
import com.finance.core.service.impl.DefaultCategoryService;
import com.finance.core.service.impl.DefaultReportService;
import com.finance.core.service.impl.DefaultStatisticsService;
import com.finance.core.service.impl.DefaultTransactionService;
import com.finance.core.service.impl.DefaultWalletService;
import com.finance.infra.codec.CsvSnapshotCodec;
import com.finance.infra.codec.JsonSnapshotCodec;
import com.finance.infra.dao.FileReportDao;
import com.finance.infra.dao.FileUserDao;
import com.finance.infra.dao.FileWalletDao;
import com.finance.infra.security.Pbkdf2PasswordHasher;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public final class Env {

    public static final LocalDate TODAY = LocalDate.parse("2026-06-15");

    public final AppConfig config = new AppConfig(Path.of("data"), 6, 80, "руб");
    public final Clock clock = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);
    public final WalletService wallets;
    public final AuthService auth;
    public final CategoryService categories;
    public final BudgetService budgets;
    public final TransactionService transactions;
    public final StatisticsService statistics;
    public final ReportService reports;
    public final AlertService alerts;

    private Env(UserDao userDao, WalletDao walletDao, ReportDao reportDao, PasswordHasher hasher) {
        wallets = new DefaultWalletService(walletDao);
        alerts = new DefaultAlertService(config);
        auth = new DefaultAuthService(userDao, hasher, config);
        categories = new DefaultCategoryService(wallets);
        budgets = new DefaultBudgetService(wallets, alerts);
        transactions = new DefaultTransactionService(wallets, alerts, clock);
        statistics = new DefaultStatisticsService(wallets);
        reports = new DefaultReportService(wallets, reportDao,
                List.of(new JsonSnapshotCodec(), new CsvSnapshotCodec()));
    }

    public static Env inMemory() {
        return new Env(new InMemoryUserDao(), new InMemoryWalletDao(), new InMemoryReportDao(),
                new FakePasswordHasher());
    }

    public static Env inMemory(InMemoryWalletDao walletDao) {
        return new Env(new InMemoryUserDao(), walletDao, new InMemoryReportDao(), new FakePasswordHasher());
    }

    public static Env inMemory(InMemoryReportDao reportDao) {
        return new Env(new InMemoryUserDao(), new InMemoryWalletDao(), reportDao, new FakePasswordHasher());
    }

    public static Env onDisk(Path directory) {
        JsonSnapshotCodec codec = new JsonSnapshotCodec();
        return new Env(new FileUserDao(directory.resolve("users.json")), new FileWalletDao(directory, codec),
                new FileReportDao(), new Pbkdf2PasswordHasher(1_000));
    }

    public CliServices cliServices() {
        return new CliServices(auth, wallets, categories, budgets, transactions, statistics, reports);
    }
}
