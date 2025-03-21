package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRelationshipService {

    private final UserRelationshipRepository userRelationshipRepository;

    public List<User> findFriendsOfUser(Integer userId) {
        return userRelationshipRepository.findAllFriends(userId);
    }

    public void saveUserRelationship(UserRelationship userRelationship) {
        userRelationshipRepository.save(userRelationship);
    }

}
