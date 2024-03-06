package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/friends")
    List<String> findAllFriendNamesById() {
        return userRelationshipRepository.findAllFriendsUsernamesFromUserId(userController.getUser().getId());
    }
}
