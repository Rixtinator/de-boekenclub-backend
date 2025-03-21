package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import com.boekenclub.boekenclub.services.BorrowBooksService;
import com.boekenclub.boekenclub.services.OwnershipService;
import com.boekenclub.boekenclub.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
@RequiredArgsConstructor
public class BorrowBooksController {

    private final UserService userService;
    private final OwnershipService ownershipService;
    private final BorrowBooksService borrowBooksService;
    private final BorrowBooksRepository borrowBooksRepository;

    @PostMapping("/books/borrow-request/{ownerId}&{bookId}")
    public HttpStatus addRequestBorrowBook(@PathVariable(name = "ownerId") Integer ownerId, @PathVariable(name = "bookId") Integer bookId) {
        User user = userService.getUser();
        Ownership ownership = ownershipService.findOwnershipByBookIdAndUserId(bookId, ownerId);
        if (borrowBooksService.isBookPresent(ownership, user)) {
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooksService.saveBorrowRequest(ownership, user);
            return HttpStatus.CREATED;
        }
    }

    // overzicht uitlenen boeken
    @GetMapping("/books/lending-requests")
    public List<BorrowBooks> getRequestsFromOwnerId() {
        return borrowBooksRepository.findRequestsByOwnerId(userService.getUser().getId());
    }

    @GetMapping("/books/lending-books")
    public List<BorrowBooks> getLendingBooksFromOwnerId() {
        return borrowBooksRepository.findBorrowingByOwnerId(userService.getUser().getId());
    }

    // overzicht lenen boeken
    @GetMapping("/books/borrowing-requests")
    public List<BorrowBooks> getRequestsFromUser() {
        return borrowBooksRepository.findRequestsByBorrowingUser(userService.getUser().getId());
    }

    @GetMapping("/books/borrowing-books")
    public List<BorrowBooks> getBorrowingBooksFromUser() {
        return borrowBooksRepository.findLendBooksByBorrowingUser(userService.getUser().getId());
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
        if (borrowBooks.getBorrowSituation().equals(BorrowSituation.BORROWING) || userService.getUser() != ownerOfBook) {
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
        if (userService.getUser() != ownerOfBook) {
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooksRepository.delete(borrowBooks);
        }
        return HttpStatus.ACCEPTED;
    }
}
