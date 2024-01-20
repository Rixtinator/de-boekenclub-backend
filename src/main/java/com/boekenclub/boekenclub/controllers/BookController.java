package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.repositories.BookRepository;
import com.boekenclub.boekenclub.models.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin (origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class BookController {

    @Autowired
    BookRepository bookRepository;

    @PostMapping("/books")
    public Book add(@RequestBody Book book) {
        if ( bookRepository.findByTitleAndAuthor(book.getTitle(), book.getAuthor()).isPresent())
            throw new IllegalArgumentException ("bestaat al");
        else return bookRepository.save(book);
    }

    @PutMapping("/books")
    Book modify(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @GetMapping("/books")
    Iterable<Book> findAll() { return bookRepository.findAll(); }

    @GetMapping("/books/{id}")
    Optional<Book> findById(@PathVariable  Integer id){
        return bookRepository.findById(id);
    }

//    @GetMapping("/books/users/{userId}")
//    Iterable<Book> findByUserId(@PathVariable Integer userId) {
//        return bookRepository.findByUserId(userId);
//    }

    @DeleteMapping("/books/{id}")
    void delete(@PathVariable int id) {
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
}