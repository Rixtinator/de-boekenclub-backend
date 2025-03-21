package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.services.BookService;
import com.boekenclub.boekenclub.services.UserRelationshipService;
import com.boekenclub.boekenclub.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@CrossOrigin (origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookController {

    private final UserService userService;
    private final BookService bookService;
    private final UserRelationshipService userRelationshipService;

    @PutMapping("/books")
    Book modify(@RequestBody Book book) {
        log.info("Received request to update book {}", book);
        return bookService.saveBook(book);
    }

    @GetMapping("/books")
    List<Book> findAll() {
        log.info("Received request to get all books");
        return bookService.getAllBooks();
    }

    @GetMapping("/books/{id}")
    Book getBookByBookId(@PathVariable Integer id) {
        log.info("Received request to get book with ID: {}", id);
        return bookService.getBooksByBookId(id);
    }

    @GetMapping("/books/user")
    Iterable<Book> getBooksFromUserId() {
        log.info("Received request to get books from user");
        return bookService.getBooksFromUserId(userService.getUser().getId());
    }

    @GetMapping("/books/users")
    Iterable<Book> getBooksFromUserAndFriends() {
        log.info("Received request to get books of user and friends");
        List<User> users = userRelationshipService.findFriendsOfUser(userService.getUser().getId());
        users.add(userService.getUser());
        if (users.isEmpty()) {
            throw new IllegalStateException("De lijst met users is leeg, er lijkt iets mis te zijn met het ophalen van vrienden van deze gebruiker.");
        }
        return bookService.getBooksFromUserList(users);
    }
}