package com.finance.cli.command;

import com.finance.cli.CommandArgs;
import com.finance.cli.CommandContext;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.User;
import com.finance.core.model.Wallet;
import java.util.List;
import java.util.Set;

public class LoginCommand implements Command {

    @Override
    public String name() {
        return "login";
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
        parsed.requirePositional(2, "login <логин> <пароль>");
        User user = context.services().auth().authenticate(parsed.positional(0), parsed.positional(1));
        Wallet wallet = context.services().wallets().open(user.login());
        context.session().start(user.login());
        context.out().println("Вы вошли как \"" + user.login() + "\". Загружено: категорий "
                + wallet.categories().size() + ", операций " + wallet.transactions().size() + ".");
    }
}
