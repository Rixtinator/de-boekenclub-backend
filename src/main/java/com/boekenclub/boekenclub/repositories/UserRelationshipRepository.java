package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface UserRelationshipRepository extends CrudRepository<UserRelationship, Integer> {

    List<UserRelationship> findUserRelationshipByUserOneId (Integer id);

    List<UserRelationship> findUserRelationshipByUserTwoId (Integer id);

}
