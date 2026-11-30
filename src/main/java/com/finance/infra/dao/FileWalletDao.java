package com.finance.infra.dao;

import com.finance.core.codec.SnapshotCodec;
import com.finance.core.dao.WalletDao;
import com.finance.core.exception.StorageException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.Wallet;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public class FileWalletDao implements WalletDao {

    private static final Pattern SAFE_LOGIN = Pattern.compile("^[a-z0-9_]{3,20}$");

    private final Path directory;
    private final SnapshotCodec codec;

    public FileWalletDao(Path directory, SnapshotCodec codec) {
        this.directory = Objects.requireNonNull(directory);
        this.codec = Objects.requireNonNull(codec);
    }

    @Override
    public Optional<Wallet> findByOwner(String login) {
        Path file = fileFor(login);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Wallet.fromSnapshot(codec.decode(FileSupport.read(file)).withOwner(login)));
        } catch (ValidationException e) {
            throw new StorageException("Файл кошелька " + file + " повреждён: " + e.getMessage());
        }
    }

    @Override
    public void save(Wallet wallet) {
        FileSupport.write(fileFor(wallet.owner()), codec.encode(wallet.toSnapshot()));
    }

    private Path fileFor(String login) {
        if (!SAFE_LOGIN.matcher(login).matches()) {
            throw new IllegalArgumentException("Недопустимый логин для имени файла: " + login);
        }
        return directory.resolve(login + ".wallet.json");
    }
}
