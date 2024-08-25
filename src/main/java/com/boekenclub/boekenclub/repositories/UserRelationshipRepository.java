package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface UserRelationshipRepository extends CrudRepository<UserRelationship, Integer> {

    // krijg lijst met alle vrienden in boekenclub, inclusief de gebruiker zelf
    @Query(value = "SELECT u " +
            "FROM User u " +
            "JOIN UserRelationship r ON u.id = r.userOne.id OR u.id = r.userTwo.id " +
            "WHERE r.relationshipType = 'FRIENDS' AND (r.userOne.id = ?1 OR r.userTwo.id = ?1)")
    List<User> findAllFriends(Integer id);

    // krijg lijst met alle eerste namen van vrienden, exclusief de gebruiker zelf
    @Query(value = "SELECT u.firstname " +
            "FROM User u " +
            "JOIN UserRelationship r ON u.id = r.userOne.id OR u.id = r.userTwo.id " +
            "WHERE r.relationshipType = 'FRIENDS' AND (r.userOne.id = ?1 OR r.userTwo.id = ?1)" +
            "AND NOT u.id = ?1")
    List<String> findAllFriendsUsernamesFromUserId(Integer id);

    @Query(value = "SELECT u " +
            "FROM User u " +
            "JOIN UserRelationship r ON u.id = r.userOne.id OR u.id = r.userTwo.id " +
            "WHERE r.relationshipType = 'REQUESTED' AND r.userTwo.id = ?1" +
            "AND NOT u.id = ?1")
    List<User> findAllRequestUsersFromUserId(Integer id);

    @Query(value = "SELECT r.id " +
            "FROM UserRelationship r " +
            "JOIN User u ON u.id = r.userOne.id OR u.id = r.userTwo.id " +
            "WHERE (r.userOne.id = ?1 AND r.userTwo.id = ?2) " +
            "OR (r.userTwo.id = ?1 AND r.userOne.id = ?2)")
    Optional<UserRelationship> findUserRelationshipByUserOneAndUserTwo(Integer askerRequestId, Integer receiverRequestId);

    @Query(value = "SELECT r " +
            "FROM UserRelationship r " +
            "JOIN User u ON u.id = r.userOne.id OR u.id = r.userTwo.id " +
            "WHERE r.relationshipType = 'REQUESTED' AND " +
            "(r.userOne.id = ?1 AND r.userTwo.id = ?2)")
    Optional<UserRelationship> findRequestedUserRelationshipByUserOneAndUserTwo(Integer askerRequestId, Integer receiverRequestId);
}
