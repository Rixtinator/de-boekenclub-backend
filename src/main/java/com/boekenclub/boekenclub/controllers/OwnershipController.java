package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class OwnershipController {

    @Autowired
    OwnershipRepository ownershipRepository;
    @Autowired
    BookRepository bookRepository;

    @Autowired
    UserController userController;
    @Autowired
    BookController bookController;
    @Autowired
    BorrowBooksController borrowBooksController;

    @PostMapping("/books")
    public Book addOwnership(@RequestBody Book book) {
        Book excistingBook = bookRepository.findByTitleAndAuthor(book.getTitle(), book.getAuthor());
        if (excistingBook == null) {
            System.out.println("boek nog niet aanwezig, wordt nu voor je opgeslagen");
            excistingBook = bookController.add(book);
        }
        saveOwnership(excistingBook, userController.getUser());
        return excistingBook;
    }

    public void saveOwnership(Book book, User user) {
        Ownership ownership = new Ownership();
        ownership.setBook(book);
        ownership.setUser(user);
        ownershipRepository.save(ownership);
    }

    @DeleteMapping("/books/{id}")
    public void deleteOwnership(@PathVariable Integer id) {
        Ownership ownership = ownershipRepository.findOwnershipByBook_IdAndUser_Id(id, userController.getUser().getId());
        borrowBooksController.deleteBorrowBooksByOwnership(ownership);
        ownershipRepository.delete(ownership);
    }
}
