package com.finance.core.util;

import com.finance.core.exception.ValidationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Dates {

    private Dates() {
    }

    public static LocalDate parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Дата не указана. Формат: ГГГГ-ММ-ДД.");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(
                    "Некорректная дата \"" + raw + "\". Формат: ГГГГ-ММ-ДД, например 2026-03-15.");
        }
    }
}
