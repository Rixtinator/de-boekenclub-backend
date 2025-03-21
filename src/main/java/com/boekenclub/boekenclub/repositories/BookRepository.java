package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BookRepository extends CrudRepository<Book, Integer> {
    Book findByTitleAndAuthor(String title, String author);

    @Query(value = "SELECT DISTINCT b " +
            "FROM Book b " +
            "JOIN Ownership o ON b.id = o.book.id " +
            "WHERE o.user.id = ?1")
    List<Book> getBooksFromUserId(Integer id);

    @Query(value = "SELECT DISTINCT b " +
            "FROM Book b " +
            "JOIN Ownership o ON b.id = o.book.id " +
            "WHERE o.user IN ?1")
    List<Book> getBooksFromUserList(List<User> users);
}
