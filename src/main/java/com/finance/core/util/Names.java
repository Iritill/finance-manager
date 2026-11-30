package com.finance.core.util;

import com.finance.core.exception.ValidationException;
import java.util.Locale;

public final class Names {

    private static final int MAX_NAME_LENGTH = 40;
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    private Names() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Название категории не указано.");
        }
        String name = collapse(raw);
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Название категории слишком длинное (максимум " + MAX_NAME_LENGTH + ").");
        }
        if (name.indexOf(',') >= 0 || hasControlCharacters(name)) {
            throw new ValidationException("Название категории не должно содержать запятых и управляющих символов.");
        }
        return name;
    }

    public static String key(String raw) {
        return raw == null ? "" : collapse(raw).toLowerCase(Locale.ROOT);
    }

    public static String description(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.trim();
        if (text.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException("Примечание слишком длинное (максимум " + MAX_DESCRIPTION_LENGTH + ").");
        }
        if (hasControlCharacters(text)) {
            throw new ValidationException("Примечание не должно содержать управляющих символов.");
        }
        return text;
    }

    private static String collapse(String raw) {
        return raw.trim().replaceAll("\\s+", " ");
    }

    private static boolean hasControlCharacters(String text) {
        return text.chars().anyMatch(Character::isISOControl);
    }
}
