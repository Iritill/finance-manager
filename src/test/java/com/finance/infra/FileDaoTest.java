package com.finance.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finance.core.exception.StorageException;
import com.finance.core.model.TransactionType;
import com.finance.core.model.User;
import com.finance.core.model.Wallet;
import com.finance.infra.codec.JsonSnapshotCodec;
import com.finance.infra.dao.FileReportDao;
import com.finance.infra.dao.FileUserDao;
import com.finance.infra.dao.FileWalletDao;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileDaoTest {

    @TempDir
    Path tmp;

    @Test
    void usersSurviveRestart() {
        Path file = tmp.resolve("sub/users.json");
        new FileUserDao(file).save(new User("anna", "hash-1"));

        FileUserDao reloaded = new FileUserDao(file);

        assertTrue(reloaded.exists("anna"));
        assertEquals("hash-1", reloaded.findByLogin("anna").orElseThrow().passwordHash());
        assertFalse(reloaded.exists("boris"));
    }

    @Test
    void corruptedUsersFileIsReported() throws IOException {
        Path file = tmp.resolve("users.json");
        Files.writeString(file, "{not json", StandardCharsets.UTF_8);

        assertThrows(StorageException.class, () -> new FileUserDao(file));
    }

    @Test
    void walletIsWrittenAndLoadedBack() {
        FileWalletDao dao = new FileWalletDao(tmp.resolve("data"), new JsonSnapshotCodec());
        Wallet wallet = new Wallet("anna");
        wallet.addCategory("Еда");
        wallet.setBudget("Еда", new BigDecimal("1000"));
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("12.30"),
                LocalDate.parse("2026-02-01"), "кофе");

        dao.save(wallet);
        Wallet loaded = dao.findByOwner("anna").orElseThrow();

        assertEquals(wallet.categories(), loaded.categories());
        assertEquals(wallet.transactions(), loaded.transactions());
        assertTrue(dao.findByOwner("nobody").isEmpty());
    }

    @Test
    void corruptedWalletFileIsReported() throws IOException {
        Files.writeString(tmp.resolve("anna.wallet.json"), "[]", StandardCharsets.UTF_8);
        FileWalletDao dao = new FileWalletDao(tmp, new JsonSnapshotCodec());

        assertThrows(StorageException.class, () -> dao.findByOwner("anna"));
    }

    @Test
    void walletDaoRejectsUnsafeLogins() {
        FileWalletDao dao = new FileWalletDao(tmp, new JsonSnapshotCodec());

        assertThrows(IllegalArgumentException.class, () -> dao.findByOwner("../evil"));
    }

    @Test
    void reportDaoWritesCreatesFoldersAndReports() {
        FileReportDao dao = new FileReportDao();
        Path file = tmp.resolve("out/report.csv");

        dao.write(file, "hello");

        assertEquals("hello", dao.read(file));
        assertThrows(StorageException.class, () -> dao.read(tmp.resolve("missing.csv")));
    }
}
