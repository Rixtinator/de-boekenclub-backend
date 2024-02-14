package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import org.springframework.data.repository.CrudRepository;

public interface BookRepository extends CrudRepository<Book, Integer> {
    Book findByTitleAndAuthor(String title, String author);
}
