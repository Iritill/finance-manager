package com.finance.cli;

import com.finance.core.config.AppConfig;
import java.io.PrintStream;

public record CommandContext(Session session, PrintStream out, AppConfig config, CliServices services) {
}
