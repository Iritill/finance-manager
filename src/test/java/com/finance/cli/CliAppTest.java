package com.finance.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.cli.command.CommandRegistry;
import com.finance.support.Env;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CliAppTest {

    @TempDir
    Path tmp;

    private ByteArrayOutputStream buffer;
    private Env env;
    private Session session;
    private CliApp app;

    @BeforeEach
    void setUp() {
        env = Env.onDisk(tmp.resolve("data"));
        app = newApp(new ByteArrayInputStream(new byte[0]));
    }

    private CliApp newApp(InputStream input) {
        buffer = new ByteArrayOutputStream();
        session = new Session();
        CommandContext context = new CommandContext(session, new PrintStream(buffer, true, StandardCharsets.UTF_8),
                env.config, env.cliServices());
        return new CliApp(CommandRegistry.defaults(), context, input);
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private void run(String... lines) {
        for (String line : lines) {
            app.execute(line);
        }
    }

    @Test
    void scriptedSessionFromInputStream() throws IOException {
        String script = String.join("\n",
                "register anna secret1",
                "category add Еда",
                "category add Зарплата",
                "income 1000 Зарплата",
                "budget set Еда 500",
                "expense 450 Еда",
                "balance",
                "exit") + "\n";
        app = newApp(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));

        app.run();

        String text = output();
        assertTrue(text.contains("Пользователь \"anna\" создан"));
        assertTrue(text.contains("[ВНИМАНИЕ] Израсходовано 90% бюджета"));
        assertTrue(text.contains("Баланс:  550.00 руб"));
        assertTrue(text.contains("До свидания!"));
        assertFalse(session.isActive());
    }

    @Test
    void walletIsSavedOnExitAndLoadedOnLogin() throws IOException {
        String first = "register anna secret1\ncategory add Еда\nincome 10 Еда\nexit\n";
        app = newApp(new ByteArrayInputStream(first.getBytes(StandardCharsets.UTF_8)));
        app.run();
        assertTrue(Files.exists(tmp.resolve("data/anna.wallet.json")));

        env = Env.onDisk(tmp.resolve("data"));
        app = newApp(new ByteArrayInputStream(new byte[0]));
        run("login anna secret1", "history");

        assertTrue(output().contains("Загружено: категорий 1, операций 1"));
        assertTrue(output().contains("Еда"));
    }

    @Test
    void commandsRequireLogin() {
        run("balance", "income 5 Еда", "category list");

        assertEquals(3, output().split("Сначала войдите", -1).length - 1);
    }

    @Test
    void wrongPasswordIsRejected() {
        run("register anna secret1", "logout", "login anna wrong", "login ghost secret1");

        assertEquals(2, output().split("Неверный логин или пароль", -1).length - 1);
        assertFalse(session.isActive());
    }

    @Test
    void usersDoNotSeeEachOthersData() {
        run("register anna secret1", "category add Секрет", "logout", "register boris secret2", "category list");

        assertTrue(output().contains("Категорий пока нет"));
        assertFalse(output().contains("Секрет\n"));
    }

    @Test
    void invalidInputNeverCrashes() {
        run("register anna secret1", "category add Еда");
        String[] lines = {
            "income", "income abc Еда", "income -5 Еда", "income 5 Нет", "expense 5 Еда --date вчера",
            "expense 5 Еда --bogus x", "category", "category fly", "category rename Еда", "budget set Еда 0",
            "budget clear Еда", "stats --from 2026-13-01", "stats extra", "history --categories Нет",
            "export", "import", "export x.txt", "foo", "income 5 \"Еда"};
        for (String line : lines) {
            assertTrue(app.execute(line), line);
        }

        assertFalse(output().contains("Внутренняя ошибка"));
    }

    @Test
    void exportAndImportThroughCommands() {
        Path csv = tmp.resolve("report.csv");
        Path json = tmp.resolve("report.json");
        run("register anna secret1", "category add Еда", "category add Зарплата", "income 1000 Зарплата",
                "expense 100 Еда", "export " + csv, "export " + json);
        run("category add Лишняя", "import " + csv);
        String afterCsv = output();
        run("import " + json, "balance", "import " + tmp.resolve("none.json"));

        assertTrue(Files.exists(csv) && Files.exists(json));
        assertTrue(afterCsv.contains("категорий 2, операций 2"));
        assertTrue(output().contains("Баланс:  900.00 руб"));
        assertTrue(output().contains("Файл не найден"));
    }

    @Test
    void statsShowPeriodCategoriesAndEmptyResult() {
        run("register anna secret1", "category add Еда", "category add Транспорт", "budget set Еда 1000",
                "expense 300 Еда --date 2026-03-05", "expense 50 Транспорт --date 2026-04-02");
        buffer.reset();

        run("stats --from 2026-03-01 --to 2026-03-31 --categories Еда");
        String march = output();
        buffer.reset();
        run("stats --from 2030-01-01");

        assertTrue(march.contains("Расходы: 300.00 руб"));
        assertTrue(march.contains("700.00"));
        assertFalse(march.contains("Транспорт"));
        assertTrue(output().contains("Нет операций за выбранный период"));
    }

    @Test
    void helpListsCommandsAndExamples() {
        run("help");

        String text = output();
        for (String word : new String[] {"register", "login", "income", "expense", "budget", "stats", "export",
            "import", "Примеры"}) {
            assertTrue(text.contains(word), word);
        }
    }

    @Test
    void exitStopsTheLoop() {
        assertFalse(app.execute("exit"));
        assertFalse(app.execute("QUIT"));
        assertTrue(app.execute("   "));
    }
}
