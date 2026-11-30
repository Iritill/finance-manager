package com.finance.infra.dao;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.finance.core.dao.UserDao;
import com.finance.core.exception.StorageException;
import com.finance.core.model.User;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class FileUserDao implements UserDao {

    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .enable(SerializationFeature.INDENT_OUTPUT);
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserDao(Path file) {
        this.file = Objects.requireNonNull(file);
        load();
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public boolean exists(String login) {
        return users.containsKey(login);
    }

    @Override
    public void save(User user) {
        users.put(user.login(), user);
        try {
            FileSupport.write(file, mapper.writeValueAsString(new UsersFile(List.copyOf(users.values()))) + "\n");
        } catch (JsonProcessingException e) {
            throw new StorageException("Не удалось сформировать файл пользователей: " + e.getOriginalMessage());
        }
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            UsersFile stored = mapper.readValue(FileSupport.read(file), UsersFile.class);
            if (stored == null || stored.users() == null) {
                throw new StorageException("Файл пользователей " + file + " повреждён: нет списка users");
            }
            for (User user : stored.users()) {
                if (user == null || user.login() == null || user.passwordHash() == null) {
                    throw new StorageException("Файл пользователей " + file + " повреждён: некорректная запись");
                }
                users.put(user.login(), user);
            }
        } catch (JsonProcessingException e) {
            throw new StorageException("Файл пользователей " + file + " повреждён: " + e.getOriginalMessage());
        }
    }

    record UsersFile(List<User> users) {
    }
}
