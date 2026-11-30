package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.exception.ValidationException;
import com.finance.core.util.Money;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyTest {

    @Test
    void parsesIntegersAndDecimalsWithDotOrComma() {
        assertEquals(new BigDecimal("1500.00"), Money.parse("1500"));
        assertEquals(new BigDecimal("1500.50"), Money.parse("1500.5"));
        assertEquals(new BigDecimal("1500.50"), Money.parse(" 1500,50 "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "abc", "-5", "0", "0.00", "1.234", "1e5", "1 000", "9999999999999"})
    void rejectsInvalidAmounts(String value) {
        assertThrows(ValidationException.class, () -> Money.parse(value));
    }

    @Test
    void rejectsNullAmount() {
        assertThrows(ValidationException.class, () -> Money.parse(null));
        assertThrows(ValidationException.class, () -> Money.requirePositive(null));
    }

    @Test
    void requirePositiveNormalizesScale() {
        assertEquals(new BigDecimal("5.00"), Money.requirePositive(new BigDecimal("5")));
        assertEquals(new BigDecimal("5.50"), Money.requirePositive(new BigDecimal("5.500")));
        assertThrows(ValidationException.class, () -> Money.requirePositive(new BigDecimal("5.555")));
        assertThrows(ValidationException.class, () -> Money.requirePositive(BigDecimal.ZERO));
    }
}
