package com.finance.core.service;

import com.finance.core.model.User;

public interface AuthService {

    User register(String login, String password);

    User authenticate(String login, String password);
}
