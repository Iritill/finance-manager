package com.finance.cli;

import com.finance.cli.command.Command;
import com.finance.core.exception.FinanceException;
import com.finance.core.service.WalletService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CliApp {

    private final Map<String, Command> commands = new HashMap<>();
    private final CommandContext context;
    private final WalletService wallets;
    private final BufferedReader in;
    private final PrintStream out;

    public CliApp(List<Command> commandList, CommandContext context, InputStream input) {
        commandList.forEach(command -> commands.put(command.name(), command));
        this.context = context;
        this.wallets = context.services().wallets();
        this.in = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.out = context.out();
    }

    public void run() throws IOException {
        out.println("Учёт личных финансов. Введите help, чтобы увидеть список команд.");
        while (true) {
            out.print(context.session().isActive() ? context.session().login() + "> " : "> ");
            out.flush();
            String line = in.readLine();
            if (line == null || !execute(line)) {
                break;
            }
        }
        shutdown();
        out.println("До свидания!");
    }

    public boolean execute(String line) {
        try {
            List<String> tokens = CommandLine.tokenize(line);
            if (tokens.isEmpty()) {
                return true;
            }
            String name = tokens.get(0).toLowerCase(Locale.ROOT);
            if (name.equals("exit") || name.equals("quit")) {
                return false;
            }
            Command command = commands.get(name);
            if (command == null) {
                out.println("Неизвестная команда \"" + name + "\". Введите help.");
                return true;
            }
            if (command.requiresLogin()) {
                context.session().login();
            }
            command.execute(tokens.subList(1, tokens.size()), context);
        } catch (FinanceException e) {
            out.println("Ошибка: " + e.getMessage());
        } catch (RuntimeException e) {
            out.println("Внутренняя ошибка: " + e);
        }
        return true;
    }

    public void shutdown() {
        if (context.session().isActive()) {
            try {
                wallets.close(context.session().login());
            } catch (RuntimeException e) {
                out.println("Не удалось сохранить кошелёк: " + e.getMessage());
            }
            context.session().end();
        }
    }
}
