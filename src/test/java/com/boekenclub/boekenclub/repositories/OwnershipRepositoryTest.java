package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OwnershipRepositoryTest extends RepositoryTestBase {

    @Autowired
    private OwnershipRepository repository;

    @Test
    void findByBookAndUserReturnsOwnership() {
        User jan = user("Jan");
        Book dune = book("Dune");
        Ownership ownership = ownership(jan, dune);

        assertThat(repository.findOwnershipByBook_IdAndUser_Id(dune.getId(), jan.getId())).isEqualTo(ownership);
        assertThat(repository.findOwnershipByBook_IdAndUser_Id(dune.getId(), user("Piet").getId())).isNull();
    }

    @Test
    void findByBookAndUserFailsOnDuplicateOwnership() {
        User jan = user("Jan");
        Book dune = book("Dune");
        ownership(jan, dune);
        ownership(jan, dune);

        assertThatThrownBy(() -> repository.findOwnershipByBook_IdAndUser_Id(dune.getId(), jan.getId()))
                .isInstanceOf(IncorrectResultSizeDataAccessException.class);
    }

    @Test
    void ownerQueriesReturnOnlyOwnersOfBook() {
        User jan = user("Jan");
        User piet = user("Piet");
        Book dune = book("Dune");
        ownership(jan, dune);
        ownership(piet, dune);
        ownership(user("Klaas"), book("Emma"));

        assertThat(repository.findOwnersByBookId(dune.getId())).containsExactlyInAnyOrder(jan, piet);
        assertThat(repository.findUsernamesByBookId(dune.getId())).containsExactlyInAnyOrder("Jan", "Piet");
    }
}
