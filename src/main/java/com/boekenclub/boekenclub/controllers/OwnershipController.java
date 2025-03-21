package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.dto.BookOwnershipDto;
import com.boekenclub.boekenclub.services.OwnershipService;
import com.boekenclub.boekenclub.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@CrossOrigin(origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api")
@RequiredArgsConstructor
public class OwnershipController {

    private final UserService userService;
    private final OwnershipService ownershipService;

    @PostMapping("/books")
    public Book addOwnership(@RequestBody Book book) {
        log.info("Received request to add ownership and book with title: {}", book.getTitle());
        return ownershipService.addOwnership(book, userService.getUser());
    }

    @GetMapping("books/{id}/ownerships")
    public BookOwnershipDto getOwnershipsByBookId(@PathVariable Integer id) {
        log.info("Received request to get ownerships of book with ID: {}", id);
        return ownershipService.getOwnershipsByBookId(id, userService.getUser().getId());
    }

    @DeleteMapping("/books/{id}")
    public void deleteOwnership(@PathVariable Integer id) {
        log.info("Received request to delete ownership with ID: {}", id);
        ownershipService.deleteOwnership(id, userService.getUser().getId());
    }
}
