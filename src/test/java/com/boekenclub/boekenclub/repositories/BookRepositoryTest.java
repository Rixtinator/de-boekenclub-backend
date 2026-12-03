package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class BookRepositoryTest extends RepositoryTestBase {

    @Autowired
    private BookRepository repository;

    @Test
    void findByTitleAndAuthorReturnsMatch() {
        Book dune = book("Dune");

        assertThat(repository.findByTitleAndAuthor("Dune", "Author")).isEqualTo(dune);
        assertThat(repository.findByTitleAndAuthor("Dune", "Someone else")).isNull();
    }

    @Test
    void getBooksFromUserIdReturnsOnlyThatUsersBooksWithoutDuplicates() {
        User jan = user("Jan");
        User piet = user("Piet");
        Book dune = book("Dune");
        ownership(jan, dune);
        ownership(jan, dune);
        ownership(piet, book("Emma"));

        assertThat(repository.getBooksFromUserId(jan.getId())).containsExactly(dune);
    }

    @Test
    void getBooksFromUserListReturnsDistinctBooksOfThoseUsers() {
        User jan = user("Jan");
        User piet = user("Piet");
        User klaas = user("Klaas");
        Book dune = book("Dune");
        Book emma = book("Emma");
        ownership(jan, dune);
        ownership(piet, dune);
        ownership(piet, emma);
        ownership(klaas, book("Ulysses"));

        assertThat(repository.getBooksFromUserList(List.of(jan, piet)))
                .containsExactlyInAnyOrder(dune, emma);
    }
}
