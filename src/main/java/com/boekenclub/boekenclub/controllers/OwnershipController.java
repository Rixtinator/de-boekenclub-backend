package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
public class OwnershipController {

    @Autowired
    OwnershipRepository ownershipRepository;

/*    @GetMapping("/ownerships/{id}")
    Optional<List<Ownership>> findOwnershipsByBookId(@PathVariable  Integer id) {
        return Optional.ofNullable(ownershipRepository.findOwnershipsByBook_Id(id));
    }*/
}
