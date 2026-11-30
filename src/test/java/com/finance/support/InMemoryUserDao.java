package com.finance.support;

import com.finance.core.dao.UserDao;
import com.finance.core.model.User;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserDao implements UserDao {

    private final Map<String, User> users = new HashMap<>();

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
    }
}
