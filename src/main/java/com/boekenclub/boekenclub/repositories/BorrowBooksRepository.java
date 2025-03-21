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

    @Query("SELECT bb FROM BorrowBooks bb " +
            "JOIN Ownership o on o.user = bb.ownership.user " +
            "WHERE o.user.id = ?1 AND bb.borrowSituation = 'BORROW_REQUEST'")
    List<BorrowBooks> findRequestsByOwnerId(Integer id);

    @Query("SELECT bb FROM BorrowBooks bb " +
            "JOIN Ownership o on o.user = bb.ownership.user " +
            "WHERE o.user.id = ?1 AND bb.borrowSituation = 'BORROWING'")
    List<BorrowBooks> findBorrowingByOwnerId(Integer id);

    @Query("SELECT bb FROM BorrowBooks bb " +
            "WHERE bb.toBorrowUser.id = ?1 " +
            "AND bb.borrowSituation = 'BORROW_REQUEST'")
    List<BorrowBooks> findRequestsByBorrowingUser(Integer id);

    @Query("SELECT bb FROM BorrowBooks bb " +
            "WHERE bb.toBorrowUser.id = ?1 " +
            "AND bb.borrowSituation = 'BORROWING'")
    List<BorrowBooks> findLendBooksByBorrowingUser(Integer id);

    Optional<BorrowBooks> findBorrowBooksById(Integer id);

    List<BorrowBooks> findBorrowBooksByOwnership_Id(Integer ownershipId);
}
