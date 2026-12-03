package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryTest extends RepositoryTestBase {

    @Autowired
    private UserRepository repository;

    @Test
    void findByEmailReturnsUser() {
        User jan = user("Jan");

        assertThat(repository.findByEmail("jan@example.com")).contains(jan);
        assertThat(repository.findByEmail("nobody@example.com")).isEmpty();
    }

    @Test
    void existsByEmailReflectsStoredUsers() {
        user("Jan");

        assertThat(repository.existsByEmail("jan@example.com")).isTrue();
        assertThat(repository.existsByEmail("nobody@example.com")).isFalse();
    }
}
