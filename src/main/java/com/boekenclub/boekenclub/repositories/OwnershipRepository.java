package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface OwnershipRepository extends CrudRepository<Ownership, Integer> {
    Ownership findOwnershipByBook_IdAndUser_Id(Integer bookId, Integer userId);

    @Query(value = "SELECT u.firstname " +
            "FROM User u " +
            "JOIN Ownership o ON u.id = o.user.id " +
            "WHERE o.book.id = ?1")
    List<String> findUsernamesByBookId(Integer id);

    @Query(value = "SELECT u " +
            "FROM User u " +
            "JOIN Ownership o ON u.id = o.user.id " +
            "WHERE o.book.id = ?1")
    List<User> findOwnersByBookId(Integer bookId);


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
