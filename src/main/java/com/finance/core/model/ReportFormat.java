package com.finance.core.model;

import com.finance.core.exception.ValidationException;
import java.nio.file.Path;
import java.util.Locale;

public enum ReportFormat {
    JSON,
    CSV;

    public static ReportFormat fromName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Формат не указан. Допустимо: json, csv.");
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Неизвестный формат \"" + raw + "\". Допустимо: json, csv.");
        }
    }

    public static ReportFormat resolve(String explicit, Path file) {
        if (explicit != null) {
            return fromName(explicit);
        }
        Path name = file.getFileName();
        String text = name == null ? "" : name.toString().toLowerCase(Locale.ROOT);
        if (text.endsWith(".json")) {
            return JSON;
        }
        if (text.endsWith(".csv")) {
            return CSV;
        }
        throw new ValidationException("Не удалось определить формат по имени файла. Укажите --format json|csv.");
    }
}
