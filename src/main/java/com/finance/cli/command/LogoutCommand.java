package com.finance.cli.command;

import com.finance.cli.CommandContext;
import java.util.List;

public class LogoutCommand implements Command {

    @Override
    public String name() {
        return "logout";
    }

    @Override
    public boolean requiresLogin() {
        return true;
    }

    @Override
    public void execute(List<String> args, CommandContext context) {
        String login = context.session().login();
        context.services().wallets().close(login);
        context.session().end();
        context.out().println("Кошелёк сохранён, вы вышли из аккаунта \"" + login + "\".");
    }
}
