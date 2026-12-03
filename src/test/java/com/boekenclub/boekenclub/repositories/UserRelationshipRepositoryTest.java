package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.models.enums.RelationshipType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class UserRelationshipRepositoryTest extends RepositoryTestBase {

    @Autowired
    private UserRelationshipRepository repository;

    // The user is returned once per friendship, next to the friends themselves.
    @Test
    void findAllFriendsRepeatsTheUserForEveryFriendship() {
        User jan = user("Jan");
        User piet = user("Piet");
        User klaas = user("Klaas");
        relationship(jan, piet, RelationshipType.FRIENDS);
        relationship(klaas, jan, RelationshipType.FRIENDS);
        relationship(jan, user("Anna"), RelationshipType.REQUESTED);

        assertThat(repository.findAllFriends(jan.getId()))
                .containsExactlyInAnyOrder(jan, piet, klaas);
    }

    @Test
    void findAllFriendNamesExcludesUserAndPendingRequests() {
        User jan = user("Jan");
        relationship(jan, user("Piet"), RelationshipType.FRIENDS);
        relationship(user("Klaas"), jan, RelationshipType.FRIENDS);
        relationship(user("Anna"), jan, RelationshipType.REQUESTED);

        assertThat(repository.findAllFriendsUsernamesFromUserId(jan.getId()))
                .containsExactlyInAnyOrder("Piet", "Klaas");
    }

    @Test
    void findAllRequestUsersReturnsOnlyIncomingRequests() {
        User jan = user("Jan");
        User anna = user("Anna");
        relationship(anna, jan, RelationshipType.REQUESTED);
        relationship(jan, user("Piet"), RelationshipType.REQUESTED);
        relationship(user("Klaas"), jan, RelationshipType.FRIENDS);

        assertThat(repository.findAllRequestUsersFromUserId(jan.getId())).containsExactly(anna);
    }

    @Test
    void findRelationshipIsEmptyWhenUsersAreUnrelated() {
        User jan = user("Jan");
        User piet = user("Piet");

        assertThat(repository.findUserRelationshipByUserOneAndUserTwo(jan.getId(), piet.getId())).isEmpty();
    }

    // The query selects r.id although the method returns Optional<UserRelationship>.
    // If this test fails, change "SELECT r.id" to "SELECT r".
    @Test
    void findRelationshipReturnsExistingRelationshipInBothDirections() {
        User jan = user("Jan");
        User piet = user("Piet");
        UserRelationship existing = relationship(jan, piet, RelationshipType.FRIENDS);

        assertThat(repository.findUserRelationshipByUserOneAndUserTwo(jan.getId(), piet.getId())).contains(existing);
        assertThat(repository.findUserRelationshipByUserOneAndUserTwo(piet.getId(), jan.getId())).contains(existing);
    }

    @Test
    void findRequestedRelationshipRespectsDirectionAndType() {
        User jan = user("Jan");
        User piet = user("Piet");
        User klaas = user("Klaas");
        UserRelationship request = relationship(jan, piet, RelationshipType.REQUESTED);
        relationship(jan, klaas, RelationshipType.FRIENDS);

        assertThat(repository.findRequestedUserRelationshipByUserOneAndUserTwo(jan.getId(), piet.getId()))
                .contains(request);
        assertThat(repository.findRequestedUserRelationshipByUserOneAndUserTwo(piet.getId(), jan.getId())).isEmpty();
        assertThat(repository.findRequestedUserRelationshipByUserOneAndUserTwo(jan.getId(), klaas.getId())).isEmpty();
    }
}
