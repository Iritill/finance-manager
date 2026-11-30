package com.finance.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.finance.core.model.Wallet;
import com.finance.support.Env;
import com.finance.support.InMemoryWalletDao;
import org.junit.jupiter.api.Test;

class DefaultWalletServiceTest {

    private final InMemoryWalletDao dao = new InMemoryWalletDao();
    private final Env env = Env.inMemory(dao);

    @Test
    void openCreatesEmptyWalletAndReusesOpenedOne() {
        Wallet first = env.wallets.open("anna");

        assertEquals(0, first.categories().size());
        assertSame(first, env.wallets.open("anna"));
    }

    @Test
    void getFailsForWalletThatIsNotOpen() {
        assertThrows(IllegalStateException.class, () -> env.wallets.get("anna"));
    }

    @Test
    void closeSavesAndNextOpenLoadsSavedData() {
        env.wallets.open("anna");
        env.categories.add("anna", "Еда");
        env.wallets.close("anna");

        Wallet reopened = env.wallets.open("anna");

        assertEquals(1, reopened.categories().size());
        assertEquals("Еда", reopened.categories().get(0).name());
    }

    @Test
    void everyChangeIsPersistedImmediately() {
        env.wallets.open("anna");
        int before = dao.saves();

        env.categories.add("anna", "Еда");
        env.categories.add("anna", "Дом");

        assertEquals(before + 2, dao.saves());
    }
}
