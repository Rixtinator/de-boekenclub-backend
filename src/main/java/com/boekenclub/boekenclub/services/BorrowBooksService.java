package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowBooksService {
    private final BorrowBooksRepository borrowBooksRepository;

    public void deleteBorrowBooksByOwnership(Ownership ownership) {
        List<BorrowBooks> borrowBooks = borrowBooksRepository.findBorrowBooksByOwnership_Id(ownership.getId());
        if (borrowBooks.isEmpty()) {
            return;
        }
        borrowBooksRepository.deleteAll(borrowBooks);
    }

    public boolean isBookPresent(Ownership ownership, User user) {
        return borrowBooksRepository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user).isPresent();
    }

    public void saveBorrowRequest(Ownership ownership, User user) {
        BorrowBooks borrowBooks = new BorrowBooks();
        borrowBooks.setOwnership(ownership);
        borrowBooks.setToBorrowUser(user);
        borrowBooks.setBorrowSituation(BorrowSituation.BORROW_REQUEST);
        borrowBooksRepository.save(borrowBooks);
    }
}
