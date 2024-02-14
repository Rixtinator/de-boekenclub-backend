package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface BookRepository extends CrudRepository<Book, Integer> {
    Book findByTitleAndAuthor(String title, String author);
}
