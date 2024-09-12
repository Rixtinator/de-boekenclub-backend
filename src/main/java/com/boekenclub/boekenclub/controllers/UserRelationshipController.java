package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.models.enums.RelationshipType;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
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
        User askerRequest = userController.getUser();
        try {
            User receiverRequest = userController.getUserByEmail(email);
            Optional<UserRelationship> relationships = userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(askerRequest.getId(), receiverRequest.getId());
            if (relationships.isPresent() || askerRequest.equals(receiverRequest)) {
                return HttpStatus.BAD_REQUEST;
            }
            userRelationship.setUserOne(askerRequest); // aanvrager
            userRelationship.setUserTwo(receiverRequest); // ontvanger
            userRelationship.setRelationshipType(RelationshipType.REQUESTED);
            userRelationshipRepository.save(userRelationship);
            return HttpStatus.CREATED;
        } catch (UsernameNotFoundException exception) {
            return HttpStatus.NOT_FOUND;
        }
    }

    @PutMapping("/update-friends")
    public HttpStatus acceptFriends(@RequestBody Integer askerRequestId) {
        // askerRequest is always userOne
        Optional<UserRelationship> userRelationship = userRelationshipRepository.findRequestedUserRelationshipByUserOneAndUserTwo(askerRequestId, userController.getUser().getId());
        if (userRelationship.isEmpty()) {
            return HttpStatus.BAD_REQUEST;
        }
        userRelationship.get().setRelationshipType(RelationshipType.FRIENDS);
        userRelationshipRepository.save(userRelationship.get());
        return HttpStatus.ACCEPTED;
    }

    @GetMapping("/friends")
    List<String> findAllFriendNamesById() {
        return userRelationshipRepository.findAllFriendsUsernamesFromUserId(userController.getUser().getId());
    }

    @GetMapping("/friend-requests")
    List<User> findAllRequestIdNamesById() {
        return userRelationshipRepository.findAllRequestUsersFromUserId(userController.getUser().getId());
    }

}
