package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowBooksRepository extends CrudRepository<BorrowBooks, Integer> {

    Optional<BorrowBooks> findBorrowBooksByOwnershipAndToBorrowUser(Ownership ownership, User user);

    Optional<BorrowBooks> findBorrowBooksByOwnershipAndBorrowingUser(Ownership ownership, User user);

    @Query("SELECT bb FROM BorrowBooks bb " +
            "JOIN Ownership o on o.user = bb.ownership.user " +
            "WHERE o.user.id = ?1 AND bb.toBorrowUser IS NOT NULL")
    List<BorrowBooks> findBorrowBooksByOwnerIdWithToBorrowUser(Integer id);

    @Query("SELECT bb FROM BorrowBooks bb " +
            "JOIN Ownership o on o.user = bb.ownership.user " +
            "WHERE o.user.id = ?1 AND bb.borrowingUser IS NOT NULL")
    List<BorrowBooks> findBorrowBooksByOwnerIdWithBorrowingUser(Integer id);

    Optional<BorrowBooks> findBorrowBooksById(Integer id);

    List<BorrowBooks> findBorrowBooksByOwnership(Ownership ownership);
}
