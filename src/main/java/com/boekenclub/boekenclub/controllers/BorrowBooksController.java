package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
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
        if (borrowBooksRepository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user).isPresent() || borrowBooksRepository.findBorrowBooksByOwnershipAndBorrowingUser(ownership, user).isPresent()) {
            return HttpStatus.BAD_REQUEST;
        } else {
            borrowBooks.setOwnership(ownership);
            borrowBooks.setToBorrowUser(user);
            borrowBooksRepository.save(borrowBooks);
            return HttpStatus.CREATED;
        }
    }

    @GetMapping("/books/borrow-requests")
    public List<BorrowBooks> getBorrowRequests() {
        return borrowBooksRepository.findBorrowBooksByOwnerIdWithToBorrowUser(userController.getUser().getId());
    }
}
