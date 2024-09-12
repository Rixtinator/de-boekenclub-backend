package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional <User> findByEmail(String email);
    Boolean existsByEmail(String email);
}
