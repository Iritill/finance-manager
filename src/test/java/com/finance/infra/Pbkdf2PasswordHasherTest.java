package com.finance.infra;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.infra.security.Pbkdf2PasswordHasher;
import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {

    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher(1_000);

    @Test
    void matchesOnlyTheOriginalPassword() {
        String stored = hasher.hash("secret1");

        assertTrue(hasher.matches("secret1", stored));
        assertFalse(hasher.matches("secret2", stored));
    }

    @Test
    void samePasswordGetsDifferentSalts() {
        assertNotEquals(hasher.hash("secret1"), hasher.hash("secret1"));
    }

    @Test
    void malformedStoredValuesDoNotMatchOrThrow() {
        assertFalse(hasher.matches("secret1", "garbage"));
        assertFalse(hasher.matches("secret1", "x$y$z"));
        assertFalse(hasher.matches("secret1", "1000$@@@$@@@"));
    }
}
