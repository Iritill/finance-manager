package com.finance.cli.command;

import com.finance.cli.CommandContext;
import java.util.List;

public interface Command {

    String name();

    boolean requiresLogin();

    void execute(List<String> args, CommandContext context);
}
