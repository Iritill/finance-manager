package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.exception.AuthenticationException;
import com.finance.core.exception.ConflictException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.User;
import com.finance.support.Env;
import org.junit.jupiter.api.Test;

class DefaultAuthServiceTest {

    private final Env env = Env.inMemory();

    @Test
    void registerStoresHashedPasswordAndNormalizesLogin() {
        User user = env.auth.register("  Anna_1 ", "secret1");

        assertEquals("anna_1", user.login());
        assertNotEquals("secret1", user.passwordHash());
    }

    @Test
    void duplicateLoginIsRejectedIgnoringCase() {
        env.auth.register("anna", "secret1");

        assertThrows(ConflictException.class, () -> env.auth.register("ANNA", "other-pass"));
    }

    @Test
    void invalidLoginsAndPasswordsAreRejected() {
        assertThrows(ValidationException.class, () -> env.auth.register("", "secret1"));
        assertThrows(ValidationException.class, () -> env.auth.register("ab", "secret1"));
        assertThrows(ValidationException.class, () -> env.auth.register("bad login", "secret1"));
        assertThrows(ValidationException.class, () -> env.auth.register("../etc", "secret1"));
        assertThrows(ValidationException.class, () -> env.auth.register("anna", "12345"));
        assertThrows(ValidationException.class, () -> env.auth.register("anna", null));
        assertThrows(ValidationException.class, () -> env.auth.register("anna", "x".repeat(101)));
    }

    @Test
    void authenticateAcceptsCorrectCredentials() {
        env.auth.register("anna", "secret1");

        assertEquals("anna", env.auth.authenticate("Anna", "secret1").login());
    }

    @Test
    void authenticateRejectsWrongPasswordAndUnknownUserWithSameMessage() {
        env.auth.register("anna", "secret1");

        AuthenticationException wrong = assertThrows(AuthenticationException.class,
                () -> env.auth.authenticate("anna", "nope"));
        AuthenticationException unknown = assertThrows(AuthenticationException.class,
                () -> env.auth.authenticate("bob", "secret1"));
        assertEquals(wrong.getMessage(), unknown.getMessage());
        assertThrows(AuthenticationException.class, () -> env.auth.authenticate("anna", null));
    }

    @Test
    void usersHaveSeparateWallets() {
        env.auth.register("anna", "secret1");
        env.auth.register("boris", "secret2");
        env.wallets.open("anna");
        env.wallets.open("boris");
        env.categories.add("anna", "Еда");

        assertEquals(1, env.categories.list("anna").size());
        assertEquals(0, env.categories.list("boris").size());
    }
}
