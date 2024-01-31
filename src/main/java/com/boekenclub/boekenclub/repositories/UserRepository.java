package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByEmail(String email);
    Boolean existsByEmail(String email);

}
