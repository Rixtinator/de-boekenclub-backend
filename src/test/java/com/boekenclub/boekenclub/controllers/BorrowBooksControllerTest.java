package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import com.boekenclub.boekenclub.services.BorrowBooksService;
import com.boekenclub.boekenclub.services.OwnershipService;
import com.boekenclub.boekenclub.services.UserService;
import java.util.List;
import java.util.Optional;
import com.boekenclub.boekenclub.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BorrowBooksController.class)
@ContextConfiguration(classes = {BorrowBooksController.class, SecurityConfiguration.class, TestSecurityBeans.class})
@WithMockUser
class BorrowBooksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private OwnershipService ownershipService;
    @MockitoBean
    private BorrowBooksService borrowBooksService;
    @MockitoBean
    private BorrowBooksRepository borrowBooksRepository;

    // These endpoints return an HttpStatus object: the real response status is
    // always 200 and the enum name is sent as the JSON body.

    private User currentUser() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1);
        when(userService.getUser()).thenReturn(user);
        return user;
    }

    private BorrowBooks storedRecord(User owner, BorrowSituation situation) {
        Ownership ownership = mock(Ownership.class);
        when(ownership.getUser()).thenReturn(owner);
        BorrowBooks borrowBook = new BorrowBooks();
        borrowBook.setOwnership(ownership);
        borrowBook.setBorrowSituation(situation);
        when(borrowBooksRepository.findBorrowBooksById(5)).thenReturn(Optional.of(borrowBook));
        return borrowBook;
    }

    @Test
    void addRequestBorrowBookCreatesRequest() throws Exception {
        User user = currentUser();
        Ownership ownership = mock(Ownership.class);
        when(ownershipService.findOwnershipByBookIdAndUserId(10, 2)).thenReturn(ownership);
        when(borrowBooksService.isBookPresent(ownership, user)).thenReturn(false);

        mockMvc.perform(post("/api/books/borrow-request/{ownerId}&{bookId}", 2, 10))
                .andExpect(status().isOk())
                .andExpect(content().json("\"CREATED\""));

        verify(borrowBooksService).saveBorrowRequest(ownership, user);
    }

    @Test
    void addRequestBorrowBookRejectsDuplicate() throws Exception {
        User user = currentUser();
        Ownership ownership = mock(Ownership.class);
        when(ownershipService.findOwnershipByBookIdAndUserId(10, 2)).thenReturn(ownership);
        when(borrowBooksService.isBookPresent(ownership, user)).thenReturn(true);

        mockMvc.perform(post("/api/books/borrow-request/{ownerId}&{bookId}", 2, 10))
                .andExpect(status().isOk())
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksService, never()).saveBorrowRequest(any(), any());
    }

    // Current behaviour: a request is saved even if that user does not own the book.
    @Test
    void addRequestBorrowBookDoesNotCheckThatOwnershipExists() throws Exception {
        User user = currentUser();
        when(ownershipService.findOwnershipByBookIdAndUserId(10, 2)).thenReturn(null);

        mockMvc.perform(post("/api/books/borrow-request/{ownerId}&{bookId}", 2, 10))
                .andExpect(content().json("\"CREATED\""));

        verify(borrowBooksService).saveBorrowRequest(null, user);
    }

    @Test
    void getRequestsFromOwnerIdReturnsRecordsForCurrentUser() throws Exception {
        currentUser();
        when(borrowBooksRepository.findRequestsByOwnerId(1)).thenReturn(List.of(new BorrowBooks()));

        mockMvc.perform(get("/api/books/lending-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(borrowBooksRepository).findRequestsByOwnerId(1);
    }

    @Test
    void getLendingBooksFromOwnerIdReturnsRecordsForCurrentUser() throws Exception {
        currentUser();
        when(borrowBooksRepository.findBorrowingByOwnerId(1)).thenReturn(List.of(new BorrowBooks()));

        mockMvc.perform(get("/api/books/lending-books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(borrowBooksRepository).findBorrowingByOwnerId(1);
    }

    @Test
    void getRequestsFromUserReturnsRecordsForCurrentUser() throws Exception {
        currentUser();
        when(borrowBooksRepository.findRequestsByBorrowingUser(1)).thenReturn(List.of(new BorrowBooks()));

        mockMvc.perform(get("/api/books/borrowing-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(borrowBooksRepository).findRequestsByBorrowingUser(1);
    }

    @Test
    void getBorrowingBooksFromUserReturnsRecordsForCurrentUser() throws Exception {
        currentUser();
        when(borrowBooksRepository.findLendBooksByBorrowingUser(1)).thenReturn(List.of(new BorrowBooks()));

        mockMvc.perform(get("/api/books/borrowing-books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(borrowBooksRepository).findLendBooksByBorrowingUser(1);
    }

    @Test
    void approveBorrowRequestMarksRecordAsBorrowing() throws Exception {
        User owner = currentUser();
        BorrowBooks request = storedRecord(owner, BorrowSituation.BORROW_REQUEST);

        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5))
                .andExpect(status().isOk())
                .andExpect(content().json("\"ACCEPTED\""));

        assertThat(request.getBorrowSituation()).isEqualTo(BorrowSituation.BORROWING);
        verify(borrowBooksRepository).save(request);
    }

    @Test
    void approveBorrowRequestRejectsUnknownId() throws Exception {
        when(borrowBooksRepository.findBorrowBooksById(5)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksRepository, never()).save(any());
    }

    @Test
    void approveBorrowRequestRejectsRecordAlreadyBorrowing() throws Exception {
        User owner = currentUser();
        storedRecord(owner, BorrowSituation.BORROWING);

        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksRepository, never()).save(any());
    }

    @Test
    void approveBorrowRequestRejectsNonOwner() throws Exception {
        currentUser();
        storedRecord(mock(User.class), BorrowSituation.BORROW_REQUEST);

        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksRepository, never()).save(any());
    }

    // Current behaviour: owners are compared with != (object identity), not by id.
    @Test
    void approveBorrowRequestRejectsOwnerLoadedAsDifferentInstance() throws Exception {
        currentUser();
        User sameOwnerOtherInstance = mock(User.class);
        when(sameOwnerOtherInstance.getId()).thenReturn(1);
        storedRecord(sameOwnerOtherInstance, BorrowSituation.BORROW_REQUEST);

        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));
    }

    @Test
    void rejectBorrowRequestDeletesRecord() throws Exception {
        User owner = currentUser();
        BorrowBooks request = storedRecord(owner, BorrowSituation.BORROW_REQUEST);

        mockMvc.perform(delete("/api/books/borrow-requests/{id}", 5))
                .andExpect(status().isOk())
                .andExpect(content().json("\"ACCEPTED\""));

        verify(borrowBooksRepository).delete(request);
    }

    @Test
    void rejectBorrowRequestRejectsUnknownId() throws Exception {
        when(borrowBooksRepository.findBorrowBooksById(5)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/books/borrow-requests/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksRepository, never()).delete(any());
    }

    @Test
    void rejectBorrowRequestRejectsNonOwner() throws Exception {
        currentUser();
        storedRecord(mock(User.class), BorrowSituation.BORROW_REQUEST);

        mockMvc.perform(delete("/api/books/borrow-requests/{id}", 5))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(borrowBooksRepository, never()).delete(any());
    }

    @Test
    @WithAnonymousUser
    void endpointsRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/books/borrow-request/{ownerId}&{bookId}", 2, 10)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/lending-requests")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/lending-books")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/borrowing-requests")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/borrowing-books")).andExpect(status().isForbidden());
        mockMvc.perform(put("/api/books/borrow-requests/approve/{id}", 5)).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/books/borrow-requests/{id}", 5)).andExpect(status().isForbidden());

        verifyNoInteractions(userService, ownershipService, borrowBooksService, borrowBooksRepository);
    }
}
