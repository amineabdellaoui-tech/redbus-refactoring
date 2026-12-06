package com.redbus.repository;

import com.redbus.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>();
    private final int capacity;

    public InMemoryUserRepository(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public void add(User user) {
        if (isFull()) {
            throw new IllegalStateException("User list is full (max " + capacity + ")");
        }
        users.add(user);
    }

    @Override
    public Optional<User> findByCredentials(String userName, String password) {
        for (User user : users) {
            if (user.checkCredentials(userName, password)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public int count() {
        return users.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
