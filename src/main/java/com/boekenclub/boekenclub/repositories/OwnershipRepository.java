package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OwnershipRepository extends CrudRepository<Ownership, Integer> {
    List<Ownership> findOwnershipsByBook_Id(Integer id);

    List<Ownership> findOwnershipsByUser_Id(Integer id);

    Ownership findOwnershipByBook_IdAndUser_Id(Integer bookId, Integer userId);

    @Query(value = "SELECT u.firstname " +
            "FROM _user u " +
            "JOIN Ownership o ON u.id = o.user_id " +
            "WHERE o.book_id = ?1",
            nativeQuery = true)
    List<String> findUsernamesByBookId(Integer id);

    @Query(value = "SELECT DISTINCT b " +
            "FROM book b " +
            "JOIN Ownership o ON b.id = o.book_id " +
            "WHERE o.user_id = ?1",
            nativeQuery = true)
    List<Book> getBooksFromUserId(Integer id);
}
