package com.redbus.repository;

import com.redbus.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void add(User user);

    Optional<User> findByCredentials(String userName, String password);

    List<User> findAll();

    int count();

    int capacity();

    default boolean isFull() {
        return count() >= capacity();
    }
}
