package com.finance.core.dao;

import com.finance.core.model.User;
import java.util.Optional;

public interface UserDao {

    Optional<User> findByLogin(String login);

    boolean exists(String login);

    void save(User user);
}
