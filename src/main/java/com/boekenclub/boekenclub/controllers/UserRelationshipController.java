package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class UserRelationshipController {

    @Autowired
    UserRelationshipRepository userRelationshipRepository;

    @PostMapping("/friends")
    public HttpStatus add(@RequestBody UserRelationship userRelationship) {
        userRelationshipRepository.save(userRelationship);
        return HttpStatus.CREATED;
    }

    @GetMapping("/friends")
    Iterable<UserRelationship> findAll() { return userRelationshipRepository.findAll(); }

    @GetMapping("/friends/{id}")
    List<String> findAllFriendNamesById(@PathVariable Integer id) {
        List<String> allFriends = new ArrayList<>();
        List<UserRelationship> userRelationshipListUserOne = userRelationshipRepository.findUserRelationshipByUserOneId(id);
        for (UserRelationship userRelationship : userRelationshipListUserOne) {
            User user = userRelationship.getUserTwo();
            allFriends.add(user.getFirstname());
        }
        List<UserRelationship> userRelationshipListUserTwo = userRelationshipRepository.findUserRelationshipByUserTwoId(id);
        for (UserRelationship userRelationship : userRelationshipListUserTwo) {
            User user = userRelationship.getUserOne();
            allFriends.add(user.getFirstname());
        }
        return allFriends;
    }

    public List<User> findAllFriends(Integer id) {
        // nu nog alle relaties, nog filteren op type 'friend'
        List<User> allFriends = new ArrayList<>();
        List<UserRelationship> userRelationshipListUserOne = userRelationshipRepository.findUserRelationshipByUserOneId(id);
        for (UserRelationship userRelationship : userRelationshipListUserOne) {
            User user = userRelationship.getUserTwo();
            allFriends.add(user);
        }
        List<UserRelationship> userRelationshipListUserTwo = userRelationshipRepository.findUserRelationshipByUserTwoId(id);
        for (UserRelationship userRelationship : userRelationshipListUserTwo) {
            User user = userRelationship.getUserOne();
            allFriends.add(user);
        }
        return allFriends;
    }
}
