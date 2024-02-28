package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import com.boekenclub.boekenclub.repositories.UserRepository;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
        // dit kan ook veel makkelijker, waarschijnlijk met spring en in repository
//        List<Ownership> ownerships = ownershipRepository.findOwnershipsByUser_Id(userController.getUser().getId());
//        List<Book> books = new ArrayList<>();
//        for (Ownership ownership : ownerships) {
//            Book book = ownership.getBook();
//            books.add(book);
//        }
        List<Book> books = ownershipRepository.getBooksFromUserId(userController.getUser().getId());
        return books;
    }

    @GetMapping("/books/users")
    Iterable<Book> getBooksFromUserAndFriends() {
        // ownership repository, geef mij alle boeken die door iemand in deze vriendenlijst heeft (overlap van boeken)
        List<User> allFriends = userRelationshipController.findAllFriends(userController.getUser().getId());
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

    // werkt nu niet omdat book verbonden is aan ownership
/*    @DeleteMapping("/books/{id}")
    void delete(@PathVariable Integer id) {
        bookRepository.deleteById(id);
    }*/

    // even uitzoeken of generieke exceptionklasse handiger is?
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    List<FieldError> methodArgumentNotValidException (MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        return result.getFieldErrors();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    String illegalArgumentException (IllegalArgumentException ex) { return ex.getMessage(); }
}