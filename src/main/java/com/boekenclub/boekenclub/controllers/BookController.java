package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import com.boekenclub.boekenclub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.Pair;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin (origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
@Slf4j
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
        log.info("Received request to save book " + book);
        return bookRepository.save(book);
    }

    @PutMapping("/books")
    Book modify(@RequestBody Book book) {
        log.info("Received request to update book " + book);
        return bookRepository.save(book);
    }

    @GetMapping("/books")
    Iterable<Book> findAll() {
        log.info("Received request to get all books");
        return bookRepository.findAll();
    }

    @GetMapping("/books/{id}")
    Optional<Book> getBookByBookId(@PathVariable Integer id) {
        log.info("Received request to get book with ID: " + id);
        Optional<Book> book = bookRepository.findById(id);
        return book;
    }

    @GetMapping("books/{id}/ownerships")
    Pair getOwnwershipsByBookId(@PathVariable Integer id) {
        log.info("Received request to get ownership of book with ID: " + id);
        List<User> owners = ownershipRepository.findOwnersByBookId(id);
        Iterator<User> iterator = owners.iterator();
        Boolean ownedByUser = false;
        while (iterator.hasNext()) {
            User owner = iterator.next();
            if(owner.getId().equals(userController.getUser().getId())) {
                iterator.remove();
                ownedByUser = true;
            }
        }
        // TODO lijst met owners terug geven en in de frontend checken
        Pair bookOwnedBy = new Pair<>(owners, ownedByUser);
        return bookOwnedBy;
    }

    @GetMapping("/books/user")
    Iterable<Book> getBooksFromUserId() {
        log.info("Received request to get books from user");
        return ownershipRepository.getBooksFromUserId(userController.getUser().getId());
    }

    @GetMapping("/books/users")
    Iterable<Book> getBooksFromUserAndFriends() {
        log.info("Received request to get books of user and friends");
        List<User> users = userRelationshipRepository.findAllFriends(userController.getUser().getId());
        users.add(userController.getUser());
        if (users.isEmpty()) {
            throw new IllegalStateException("De lijst met users is leeg, er lijkt iets mis te zijn met het ophalen van vrienden van deze gebruiker.");
        }
        return ownershipRepository.getBooksFromUserList(users);
    }
}