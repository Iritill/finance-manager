package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.ReportFormat;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public class ExportCommand implements Command {

    @Override
    public String name() {
        return "export";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        CommandArgs parsed = CommandArgs.parse(args, Set.of("format"));
        parsed.requirePositional(1, "export <файл> [--format json|csv]");
        Path file = toPath(parsed.positional(0));
        ReportFormat format = ReportFormat.resolve(parsed.option("format"), file);
        context.services().reports().export(context.session().login(), file, format);
        context.out().println("Кошелёк выгружен в файл " + file + " (" + format + ").");
    }

    static Path toPath(String raw) {
        try {
            return Path.of(raw);
        } catch (InvalidPathException e) {
            throw new ValidationException("Некорректный путь к файлу: " + raw);
        }
    }
}
