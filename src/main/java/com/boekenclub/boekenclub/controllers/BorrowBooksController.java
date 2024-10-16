package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class BorrowBooksController {

    @Autowired
    UserController userController;

    @Autowired
    BorrowBooksRepository borrowBooksRepository;

    @Autowired
    OwnershipRepository ownershipRepository;

    @PostMapping("/books/borrow-request/{ownerId}&{bookId}")
    public HttpStatus addRequestBorrowBook(@PathVariable(name = "ownerId") Integer ownerId, @PathVariable(name = "bookId") Integer bookId) {
        BorrowBooks borrowBooks = new BorrowBooks();

        User user = userController.getUser();
        Ownership ownership = ownershipRepository.findOwnershipByBook_IdAndUser_Id(bookId, ownerId);
        if (borrowBooksRepository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user).isPresent()) {
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooks.setOwnership(ownership);
            borrowBooks.setToBorrowUser(user);
            borrowBooks.setBorrowSituation(BorrowSituation.BORROW_REQUEST);
            borrowBooksRepository.save(borrowBooks);
            return HttpStatus.CREATED;
        }
    }

    // overzicht uitlenen boeken
    @GetMapping("/books/lending-requests")
    public List<BorrowBooks> getRequestsFromOwnerId() {
        return borrowBooksRepository.findRequestsByOwnerId(userController.getUser().getId());
    }
    @GetMapping("/books/lending-books")
    public List<BorrowBooks> getLendingBooksFromOwnerId() {
        return borrowBooksRepository.findBorrowingByOwnerId(userController.getUser().getId());
    }

    // overzicht lenen boeken
    @GetMapping("/books/borrowing-requests")
    public List<BorrowBooks> getRequestsFromUser() {
        return borrowBooksRepository.findRequestsByBorrowingUser(userController.getUser().getId());
    }

    @GetMapping("/books/borrowing-books")
    public List<BorrowBooks> getBorrowingBooksFromUser() {
        return borrowBooksRepository.findLendBooksByBorrowingUser(userController.getUser().getId());
    }

    @PutMapping ("/books/borrow-requests/approve/{borrowId}")
    public HttpStatus approveBorrowRequest(@PathVariable(name = "borrowId") Integer borrowId) {
        Optional<BorrowBooks> borrowBooksOptional = borrowBooksRepository.findBorrowBooksById(borrowId);
        if (borrowBooksOptional.isEmpty()) {
            // borrow books is not found
            return HttpStatus.BAD_REQUEST;
        }
        BorrowBooks borrowBooks = borrowBooksOptional.get();

        User ownerOfBook = borrowBooks.getOwnership().getUser();
        if (borrowBooks.getBorrowSituation().equals(BorrowSituation.BORROWING) || userController.getUser() != ownerOfBook) {
            // book is already borrowed by someone else or book is not yours to lent
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooks.setBorrowSituation(BorrowSituation.BORROWING);
            borrowBooksRepository.save(borrowBooks);
        }
        return HttpStatus.ACCEPTED;
    }

    @DeleteMapping ("/books/borrow-requests/{borrowId}")
    public HttpStatus rejectBorrowRequest(@PathVariable(name = "borrowId") Integer borrowId) {
        Optional<BorrowBooks> borrowBooksOptional = borrowBooksRepository.findBorrowBooksById(borrowId);
        if (borrowBooksOptional.isEmpty()) {
            // borrow books is not found
            return HttpStatus.BAD_REQUEST;
        }
        BorrowBooks borrowBooks = borrowBooksOptional.get();

        User ownerOfBook = borrowBooks.getOwnership().getUser();
        if (userController.getUser() != ownerOfBook) {
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooksRepository.delete(borrowBooks);
        }
        return HttpStatus.ACCEPTED;
    }

    public void deleteBorrowBooksByOwnership(Ownership ownership) {
        List<BorrowBooks> borrowBooks = borrowBooksRepository.findBorrowBooksByOwnership(ownership);
        if (borrowBooks.isEmpty()) {
            return;
        }
        for (BorrowBooks book : borrowBooks) {
            borrowBooksRepository.delete(book);
        }
    }
}
