package com.finance.cli;

import com.finance.core.exception.ValidationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record CommandArgs(List<String> positional, Map<String, String> options) {

    public static CommandArgs parse(List<String> tokens, Set<String> allowedOptions) {
        List<String> positional = new ArrayList<>();
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (!token.startsWith("--")) {
                positional.add(token);
                continue;
            }
            String name = token.substring(2);
            if (!allowedOptions.contains(name)) {
                throw new ValidationException("Неизвестная опция --" + name + " для этой команды.");
            }
            if (i + 1 >= tokens.size() || tokens.get(i + 1).startsWith("--")) {
                throw new ValidationException("Для опции --" + name + " нужно указать значение.");
            }
            options.put(name, tokens.get(++i));
        }
        return new CommandArgs(positional, options);
    }

    public void requirePositional(int count, String usage) {
        if (positional.size() != count) {
            throw new ValidationException("Неверное число аргументов. Использование: " + usage);
        }
    }

    public String positional(int index) {
        return positional.get(index);
    }

    public String option(String name) {
        return options.get(name);
    }
}
