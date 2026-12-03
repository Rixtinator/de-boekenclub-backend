package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.dto.BookOwnershipDto;
import com.boekenclub.boekenclub.repositories.OwnershipRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OwnershipServiceTest {

    @Mock
    private BookService bookService;
    @Mock
    private BorrowBooksService borrowBooksService;
    @Mock
    private OwnershipRepository ownershipRepository;

    @InjectMocks
    private OwnershipService ownershipService;

    private static User userWithId(int id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }

    @Test
    void getOwnershipsSeparatesCurrentUserFromOtherOwners() {
        User current = userWithId(1);
        User other = userWithId(2);
        when(ownershipRepository.findOwnersByBookId(10)).thenReturn(List.of(current, other));

        BookOwnershipDto result = ownershipService.getOwnershipsByBookId(10, 1);

        // Recursive comparison avoids depending on the DTO's accessor names.
        assertThat(result).usingRecursiveComparison()
                .isEqualTo(new BookOwnershipDto(List.of(other), true));
    }

    @Test
    void getOwnershipsWhenCurrentUserDoesNotOwnBook() {
        User other = userWithId(2);
        when(ownershipRepository.findOwnersByBookId(10)).thenReturn(List.of(other));

        BookOwnershipDto result = ownershipService.getOwnershipsByBookId(10, 1);

        assertThat(result).usingRecursiveComparison()
                .isEqualTo(new BookOwnershipDto(List.of(other), false));
    }

    @Test
    void getOwnershipsWhenBookHasNoOwners() {
        when(ownershipRepository.findOwnersByBookId(10)).thenReturn(List.of());

        BookOwnershipDto result = ownershipService.getOwnershipsByBookId(10, 1);

        assertThat(result).usingRecursiveComparison()
                .isEqualTo(new BookOwnershipDto(List.of(), false));
    }

    @Test
    void addOwnershipLinksFoundBookToUser() {
        Book requested = mock(Book.class);
        Book stored = mock(Book.class);
        User user = mock(User.class);
        when(bookService.findOrAddBook(requested)).thenReturn(stored);

        Book result = ownershipService.addOwnership(requested, user);

        assertThat(result).isSameAs(stored);
        ArgumentCaptor<Ownership> captor = ArgumentCaptor.forClass(Ownership.class);
        verify(ownershipRepository).save(captor.capture());
        assertThat(captor.getValue().getBook()).isSameAs(stored);
        assertThat(captor.getValue().getUser()).isSameAs(user);
    }

    @Test
    void deleteOwnershipRemovesBorrowRecordsBeforeOwnership() {
        Ownership ownership = mock(Ownership.class);
        // The first argument of deleteOwnership is used as a book id.
        when(ownershipRepository.findOwnershipByBook_IdAndUser_Id(10, 1)).thenReturn(ownership);

        ownershipService.deleteOwnership(10, 1);

        InOrder order = inOrder(borrowBooksService, ownershipRepository);
        order.verify(borrowBooksService).deleteBorrowBooksByOwnership(ownership);
        order.verify(ownershipRepository).delete(ownership);
    }

    @Test
    void findOwnershipByBookIdAndUserIdReturnsOwnership() {
        Ownership ownership = mock(Ownership.class);
        when(ownershipRepository.findOwnershipByBook_IdAndUser_Id(10, 1)).thenReturn(ownership);

        assertThat(ownershipService.findOwnershipByBookIdAndUserId(10, 1)).isSameAs(ownership);
    }
}
