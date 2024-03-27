package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.models.enums.RelationshipType;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class UserRelationshipController {

    @Autowired
    UserRelationshipRepository userRelationshipRepository;

    @Autowired
    UserController userController;

    @PostMapping("/friends")
    public HttpStatus add(@RequestBody UserRelationship userRelationship) {
        userRelationshipRepository.save(userRelationship);
        return HttpStatus.CREATED;
    }

    @PostMapping("/add-new-friends")
    public HttpStatus addFriendRequest(@RequestBody String email) {
        UserRelationship userRelationship = new UserRelationship();
        User user1 = userController.getUser();
        User user2 = userController.getUserByEmail(email);
        if (user2 == null) {
            return HttpStatus.NOT_FOUND;
        }
        Optional<UserRelationship> relationships = userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(user1, user2);
        if (relationships.isPresent() || user1.equals(user2)) {
            return HttpStatus.BAD_REQUEST;
        }
        userRelationship.setUserOne(user1);
        userRelationship.setUserTwo(user2);
        userRelationship.setRelationshipType(RelationshipType.REQUESTED);
        userRelationshipRepository.save(userRelationship);
        return HttpStatus.CREATED;
    }

//    @PutMapping("/update-friends")
//    public HttpStatus updateFriendRequest(@RequestBody User user) {
//        Optional<UserRelationship> userRelationship = userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(user, userController.getUser());
//        if (userRelationship.isEmpty()) {
//            return HttpStatus.BAD_REQUEST;
//        }
//        userRelationshipRepository.save(userRelationship.get());
//        return HttpStatus.ACCEPTED;
//    }

    @GetMapping("/friends")
    List<String> findAllFriendNamesById() {
        return userRelationshipRepository.findAllFriendsUsernamesFromUserId(userController.getUser().getId());
    }

    @GetMapping("/friend-requests")
    List<User> findAllRequestNamesById() {
        return userRelationshipRepository.findAllRequestUsersFromUserId(userController.getUser().getId());
    }

}
