package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.core.model.ImportResult;
import com.finance.core.model.ReportFormat;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public class ImportCommand implements Command {

    @Override
    public String name() {
        return "import";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        CommandArgs parsed = CommandArgs.parse(args, Set.of("format"));
        parsed.requirePositional(1, "import <файл> [--format json|csv]");
        Path file = ExportCommand.toPath(parsed.positional(0));
        ReportFormat format = ReportFormat.resolve(parsed.option("format"), file);
        ImportResult result = context.services().reports().importFrom(context.session().login(), file, format);
        context.out().println("Загружено из " + file + ": категорий " + result.categories()
                + ", операций " + result.transactions() + ". Данные кошелька заменены.");
    }
}
