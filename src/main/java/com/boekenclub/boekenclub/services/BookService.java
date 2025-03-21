package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;

    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        bookRepository.findAll().forEach(books::add);
        return books;
    }

    public Book getBooksByBookId(Integer id) {
        Optional<Book> book = bookRepository.findById(id);
        return book.orElse(null);
    }

    public Book findOrAddBook(Book book) {
        Book excistingBook = bookRepository.findByTitleAndAuthor(book.getTitle(), book.getAuthor());
        if (excistingBook == null) {
            log.info("Book: {} doesn't exist yet, the book is being added.", book);
            excistingBook = bookRepository.save(book);
        }
        return excistingBook;
    }

    public List<Book> getBooksFromUserId(Integer userId) {
        return bookRepository.getBooksFromUserId(userId);
    }

    public List<Book> getBooksFromUserList(List<User> users) {
        return bookRepository.getBooksFromUserList(users);
    }
}
