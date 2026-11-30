package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.User;
import java.util.List;
import java.util.Set;

public class RegisterCommand implements Command {

    @Override
    public String name() {
        return "register";
    }

    @Override
    public boolean requiresLogin() {
        return false;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        if (context.session().isActive()) {
            throw new ValidationException("Сначала выйдите из текущего аккаунта: logout.");
        }
        CommandArgs parsed = CommandArgs.parse(args, Set.of());
        parsed.requirePositional(2, "register <логин> <пароль>");
        User user = context.services().auth().register(parsed.positional(0), parsed.positional(1));
        context.services().wallets().open(user.login());
        context.session().start(user.login());
        context.out().println("Пользователь \"" + user.login() + "\" создан, вы вошли в систему.");
        context.out().println("Подсказка: начните с категорий, например: category add Еда");
    }
}
