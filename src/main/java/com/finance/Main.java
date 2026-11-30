package com.finance;

import com.finance.cli.CliApp;
import com.finance.cli.CliServices;
import com.finance.cli.CommandContext;
import com.finance.cli.Session;
import com.finance.cli.command.CommandRegistry;
import com.finance.core.codec.SnapshotCodec;
import com.finance.core.config.AppConfig;
import com.finance.core.service.AlertService;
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
import com.finance.infra.config.ConfigLoader;
import com.finance.infra.dao.FileReportDao;
import com.finance.infra.dao.FileUserDao;
import com.finance.infra.dao.FileWalletDao;
import com.finance.infra.security.Pbkdf2PasswordHasher;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        AppConfig config;
        try {
            config = ConfigLoader.load(resolveConfigPath(args));
        } catch (IllegalArgumentException | IOException e) {
            System.err.println("Ошибка конфигурации: " + e.getMessage());
            System.exit(1);
            return;
        }
        SnapshotCodec jsonCodec = new JsonSnapshotCodec();
        WalletService wallets = new DefaultWalletService(new FileWalletDao(config.dataDir(), jsonCodec));
        AlertService alerts = new DefaultAlertService(config);
        CliServices services = new CliServices(
                new DefaultAuthService(new FileUserDao(config.dataDir().resolve("users.json")),
                        new Pbkdf2PasswordHasher(), config),
                wallets,
                new DefaultCategoryService(wallets),
                new DefaultBudgetService(wallets, alerts),
                new DefaultTransactionService(wallets, alerts, Clock.systemDefaultZone()),
                new DefaultStatisticsService(wallets),
                new DefaultReportService(wallets, new FileReportDao(), List.of(jsonCodec, new CsvSnapshotCodec())));
        CommandContext context = new CommandContext(new Session(), out, config, services);
        new CliApp(CommandRegistry.defaults(), context, System.in).run();
    }

    private static Path resolveConfigPath(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--config")) {
                return Path.of(args[i + 1]);
            }
        }
        Path local = Path.of("app.properties");
        return Files.isRegularFile(local) ? local : null;
    }
}
