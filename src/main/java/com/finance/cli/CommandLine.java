package com.finance.cli;

import com.finance.core.exception.ValidationException;
import java.util.ArrayList;
import java.util.List;

final class CommandLine {

    private CommandLine() {
    }

    static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        boolean started = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                quoted = !quoted;
                started = true;
            } else if (Character.isWhitespace(c) && !quoted) {
                if (started) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    started = false;
                }
            } else {
                current.append(c);
                started = true;
            }
        }
        if (quoted) {
            throw new ValidationException("Не закрыты кавычки в команде.");
        }
        if (started) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
