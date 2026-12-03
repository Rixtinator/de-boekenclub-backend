package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.*;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.models.enums.RelationshipType;
import com.boekenclub.boekenclub.models.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

/** Runs against in-memory H2. Adjust the helpers if your entities require more fields. */
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.globally_quoted_identifiers=true",
        "spring.jpa.properties.hibernate.globally_quoted_identifiers_skip_column_definitions=true",
        "spring.flyway.enabled=false",
        "spring.liquibase.enabled=false",
        "spring.sql.init.mode=never"
})
abstract class RepositoryTestBase {

    @Autowired
    protected TestEntityManager entityManager;

    protected User user(String firstname) {
        return entityManager.persist(new User(firstname, "Tester",
                firstname.toLowerCase() + "@example.com", "encoded-password", Role.USER));
    }

    protected Book book(String title) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Author");
        book.setImgUrl("image");
        book.setSummary("Summary");
        return entityManager.persist(book);
    }

    protected Ownership ownership(User user, Book book) {
        Ownership ownership = new Ownership();
        ownership.setUser(user);
        ownership.setBook(book);
        return entityManager.persist(ownership);
    }

    protected BorrowBooks borrow(Ownership ownership, User borrower, BorrowSituation situation) {
        BorrowBooks borrowBooks = new BorrowBooks();
        borrowBooks.setOwnership(ownership);
        borrowBooks.setToBorrowUser(borrower);
        borrowBooks.setBorrowSituation(situation);
        return entityManager.persist(borrowBooks);
    }

    protected UserRelationship relationship(User one, User two, RelationshipType type) {
        UserRelationship relationship = new UserRelationship();
        relationship.setUserOne(one);
        relationship.setUserTwo(two);
        relationship.setRelationshipType(type);
        return entityManager.persist(relationship);
    }
}
