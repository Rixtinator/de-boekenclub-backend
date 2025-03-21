package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.dto.BookOwnershipDto;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OwnershipService {

    private final BookService bookService;
    private final BorrowBooksService borrowBooksService;
    private final OwnershipRepository ownershipRepository;

    public BookOwnershipDto getOwnershipsByBookId(Integer bookId, Integer currentUserId) {
        List<User> allOwners = ownershipRepository.findOwnersByBookId(bookId);

        boolean isOwnedByCurrentUser = false;

        List<User> otherOwners = new ArrayList<>();
        for (User user : allOwners) {
            if (user.getId().equals(currentUserId)) {
                isOwnedByCurrentUser = true;
            } else {
                otherOwners.add(user);
            }
        }

        return new BookOwnershipDto(otherOwners, isOwnedByCurrentUser);
    }

    public Book addOwnership(Book book, User user) {
        Book bookToOwn = bookService.findOrAddBook(book);
        saveOwnership(bookToOwn, user);
        return bookToOwn;
    }

    public void deleteOwnership(Integer ownershipId, Integer userId) {
        Ownership ownership = ownershipRepository.findOwnershipByBook_IdAndUser_Id(ownershipId, userId);
        //TODO wat als er meer dan 1 of null gevonden worden, juist http status teruggeven (nu is dat unauthorized)
        borrowBooksService.deleteBorrowBooksByOwnership(ownership);
        ownershipRepository.delete(ownership);
    }

    public Ownership findOwnershipByBookIdAndUserId(Integer bookId, Integer userId) {
        return ownershipRepository.findOwnershipByBook_IdAndUser_Id(bookId, userId);
    }

    private void saveOwnership(Book book, User user) {
        Ownership ownership = new Ownership();
        ownership.setBook(book);
        ownership.setUser(user);
        ownershipRepository.save(ownership);
    }
}

