package org.example.repository;

import org.example.model.User;

public interface IUserRepository {
    User findBy(String username, String passwd);

    Iterable<User> getFriendsOf(User user);
}

