package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class BorrowBooksRepositoryTest extends RepositoryTestBase {

    @Autowired
    private BorrowBooksRepository repository;

    @Test
    void findByOwnershipAndBorrowerReturnsMatchingRecord() {
        User borrower = user("Piet");
        Ownership ownership = ownership(user("Jan"), book("Dune"));
        BorrowBooks borrowBooks = borrow(ownership, borrower, BorrowSituation.BORROW_REQUEST);

        assertThat(repository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, borrower)).contains(borrowBooks);
        assertThat(repository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user("Klaas"))).isEmpty();
    }

    @Test
    void ownerQueriesFilterByOwnerAndSituation() {
        User owner = user("Jan");
        User borrower = user("Piet");
        Ownership ownership = ownership(owner, book("Dune"));
        BorrowBooks request = borrow(ownership, borrower, BorrowSituation.BORROW_REQUEST);
        BorrowBooks loan = borrow(ownership, user("Klaas"), BorrowSituation.BORROWING);

        assertThat(repository.findRequestsByOwnerId(owner.getId())).containsExactly(request);
        assertThat(repository.findBorrowingByOwnerId(owner.getId())).containsExactly(loan);
        assertThat(repository.findRequestsByOwnerId(borrower.getId())).isEmpty();
    }

    @Test
    void ownerQueriesForOwnerWithSeveralBooks() {
        User owner = user("Jan");
        User borrower = user("Piet");
        Ownership first = ownership(owner, book("Dune"));
        Ownership second = ownership(owner, book("Emma"));
        BorrowBooks request = borrow(first, borrower, BorrowSituation.BORROW_REQUEST);
        BorrowBooks loan = borrow(second, borrower, BorrowSituation.BORROWING);

        assertThat(repository.findRequestsByOwnerId(owner.getId())).containsExactly(request);
        assertThat(repository.findBorrowingByOwnerId(owner.getId())).containsExactly(loan);
    }

    @Test
    void borrowerQueriesFilterByBorrowerAndSituation() {
        User borrower = user("Piet");
        Ownership ownership = ownership(user("Jan"), book("Dune"));
        BorrowBooks request = borrow(ownership, borrower, BorrowSituation.BORROW_REQUEST);
        BorrowBooks loan = borrow(ownership, borrower, BorrowSituation.BORROWING);

        assertThat(repository.findRequestsByBorrowingUser(borrower.getId())).containsExactly(request);
        assertThat(repository.findLendBooksByBorrowingUser(borrower.getId())).containsExactly(loan);
    }

    @Test
    void findByIdAndByOwnershipIdReturnRecords() {
        Ownership ownership = ownership(user("Jan"), book("Dune"));
        BorrowBooks borrowBooks = borrow(ownership, user("Piet"), BorrowSituation.BORROW_REQUEST);

        assertThat(repository.findBorrowBooksById(Math.toIntExact(borrowBooks.getId()))).contains(borrowBooks);
        assertThat(repository.findBorrowBooksByOwnership_Id(ownership.getId())).containsExactly(borrowBooks);
    }
}
