package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import com.boekenclub.boekenclub.repositories.UserRepository;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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

    @PostMapping("/books")
    public Book add(@RequestBody Book book) {
        if ( bookRepository.findByTitleAndAuthor(book.getTitle(), book.getAuthor()).isPresent())
            throw new IllegalArgumentException ("bestaat al");
        else {
            Book savedBook = bookRepository.save(book);
            ownershipRepository.save(setOwnership(book, getUser()));
            return savedBook;
        }
    }

    @PutMapping("/books")
    Book modify(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @GetMapping("/books")
    Iterable<Book> findAll() { return bookRepository.findAll(); }

    @GetMapping("/books/{id}")
    Optional<Pair> getByBookId(@PathVariable Integer id){
        Optional<Book> book = bookRepository.findById(id);
        List<Ownership> ownerships = ownershipRepository.findOwnershipsByBook_Id(id);
        List<String> owners = new ArrayList<>();
        for (Ownership ownership : ownerships) {
            User user = ownership.getUser();
            owners.add(user.getFirstname());
        }

        Pair bookAndOwners = new Pair<>(book.get(), owners);
        return Optional.of(bookAndOwners);
    }

    @GetMapping("/books/user")
    Iterable<Book> getBooksFromUserId() {
        List<Ownership> ownerships = ownershipRepository.findOwnershipsByUser_Id(getUser().getId());
        List<Book> books = new ArrayList<>();
        for (Ownership ownership : ownerships) {
            Book book = ownership.getBook();
            books.add(book);
        }
        return books;
    }

    @GetMapping("/books/users")
    Iterable<Book> getBooksFromUserAndFriends() {
        List<User> allFriends = findAllFriends();
        List<Book> books = (List<Book>) getBooksFromUserId();
        for (User user : allFriends) {
            List<Ownership> ownerships = ownershipRepository.findOwnershipsByUser_Id(user.getId());
            for (Ownership ownership : ownerships) {
                Book book = ownership.getBook();
                books.add(book);
            }
        }
        return books;
    }

    private List<User> findAllFriends() {
        // nu nog alle relaties, nog filteren op type 'friend'
        List<User> allFriends = new ArrayList<>();
        List<UserRelationship> userRelationshipListUserOne = userRelationshipRepository.findUserRelationshipByUserOneId(getUser().getId());
        for (UserRelationship userRelationship : userRelationshipListUserOne) {
            User user = userRelationship.getUserTwo();
            allFriends.add(user);
        }
        List<UserRelationship> userRelationshipListUserTwo = userRelationshipRepository.findUserRelationshipByUserTwoId(getUser().getId());
        for (UserRelationship userRelationship : userRelationshipListUserTwo) {
            User user = userRelationship.getUserOne();
            allFriends.add(user);
        }
        return allFriends;
    }

    @DeleteMapping("/books/{id}")
    void delete(@PathVariable Integer id) {
        bookRepository.deleteById(id);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    List<FieldError> methodArgumentNotValidException (MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        return result.getFieldErrors(); }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    String illegalArgumentException (IllegalArgumentException ex) { return ex.getMessage(); }


    User getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();
        return userRepository.findByEmail(currentPrincipalName);
    }

    Ownership setOwnership(Book book, User user) {
        Ownership newOwnership = new Ownership();
        newOwnership.setBook(book);
        newOwnership.setUser(user);
        return newOwnership;
    }
}