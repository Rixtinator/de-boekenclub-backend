package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import com.boekenclub.boekenclub.repositories.UserRepository;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin (origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class BookController {

    @Autowired
    BookRepository bookRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    OwnershipRepository ownershipRepository;

    @Autowired
    UserRelationshipRepository userRelationshipRepository;

    @Autowired
    UserRelationshipController userRelationshipController;

    @Autowired
    UserController userController;

    public Book add(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @PutMapping("/books")
    Book modify(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @GetMapping("/books")
    Iterable<Book> findAll() { return bookRepository.findAll(); }

    @GetMapping("/books/{id}")
    Optional<Pair> getBookAndOwnersByBookId(@PathVariable Integer id){
        Optional<Book> book = bookRepository.findById(id);
        // kijken of spring hier iets voor (pagination heet het in php) (PagingAndSortingRepository)
        List<String> owners = ownershipRepository.findUsernamesByBookId(id);
        Pair bookAndOwners = new Pair<>(book.get(), owners);
        return Optional.of(bookAndOwners);
    }

    @GetMapping("/books/user")
    Iterable<Book> getBooksFromUserId() {
        return ownershipRepository.getBooksFromUserId(userController.getUser().getId());
    }

    @GetMapping("/books/users")
    Iterable<Book> getBooksFromUserAndFriends() {
        List<User> users = userRelationshipRepository.findAllFriends(userController.getUser().getId());
        users.add(userController.getUser());
        if (users.isEmpty()) {
            throw new IllegalStateException("De lijst met users is leeg, er lijkt iets mis te zijn met het ophalen van vrienden van deze gebruiker.");
        }
        List<Book> books = ownershipRepository.getBooksFromUserList(users);
        if (books.isEmpty()) {
            throw new IllegalStateException("De lijst met books is leeg, er lijkt iets mis te zijn met het ophalen van vrienden van deze gebruiker.");
        }
        return books;
    }

    // werkt nu niet omdat book verbonden is aan ownership
/*    @DeleteMapping("/books/{id}")
    void delete(@PathVariable Integer id) {
        bookRepository.deleteById(id);
    }*/
}