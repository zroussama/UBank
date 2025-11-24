package com.banking.core.service;

import com.banking.core.entity.User;

public interface IAuthService {
    String login(String email, String password);

    User register(String email, String password, String firstName, String lastName);

    User getCurrentUser();
}
