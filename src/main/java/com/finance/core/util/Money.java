package com.finance.core.util;

import com.finance.core.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("^\\d{1,12}([.,]\\d{1,2})?$");

    private Money() {
    }

    public static BigDecimal parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Сумма не указана.");
        }
        String text = raw.trim();
        if (!AMOUNT.matcher(text).matches()) {
            throw new ValidationException("Некорректная сумма \"" + raw
                    + "\". Пример: 1500 или 1500.50 (до 2 знаков после запятой, не более 12 цифр).");
        }
        return requirePositive(new BigDecimal(text.replace(',', '.')));
    }

    public static BigDecimal requirePositive(BigDecimal value) {
        if (value == null) {
            throw new ValidationException("Сумма не указана.");
        }
        if (value.scale() > 2 && value.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Сумма должна иметь не более 2 знаков после запятой.");
        }
        if (value.signum() <= 0) {
            throw new ValidationException("Сумма должна быть больше нуля.");
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2);
    }

    public static String format(BigDecimal amount, String currency) {
        return amount.toPlainString() + " " + currency;
    }
}
