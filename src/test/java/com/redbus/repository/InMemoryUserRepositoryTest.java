package com.redbus.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.model.User;
import org.junit.jupiter.api.Test;

class InMemoryUserRepositoryTest {

    @Test
    void findByCredentials() {
        InMemoryUserRepository repository = new InMemoryUserRepository(2);
        User amine = new User("amine", "pass123", "U100", "amine@mail.com", 612345678L);
        repository.add(amine);

        assertEquals(amine, repository.findByCredentials("amine", "pass123").get());
        assertFalse(repository.findByCredentials("amine", "wrong").isPresent());
        assertFalse(repository.findByCredentials("other", "pass123").isPresent());
    }

    @Test
    void capacityIsRespected() {
        InMemoryUserRepository repository = new InMemoryUserRepository(1);
        repository.add(new User("a", "a", "a", "a@example.com", 1));

        assertTrue(repository.isFull());
        assertThrows(IllegalStateException.class,
                () -> repository.add(new User("b", "b", "b", "b@example.com", 2)));
    }
}
