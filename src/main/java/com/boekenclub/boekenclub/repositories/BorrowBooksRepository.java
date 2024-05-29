package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface BorrowBooksRepository extends CrudRepository<BorrowBooks, Integer> {

    Optional<BorrowBooks> findBorrowBooksByOwnershipAndToBorrowUser(Ownership ownership, User user);

    Optional<BorrowBooks> findBorrowBooksByOwnershipAndBorrowingUser(Ownership ownership, User user);
}
