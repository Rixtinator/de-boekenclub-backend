package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.BorrowBooks;
import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.BorrowSituation;
import com.boekenclub.boekenclub.repositories.BorrowBooksRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowBooksServiceTest {

    @Mock
    private BorrowBooksRepository borrowBooksRepository;

    @InjectMocks
    private BorrowBooksService borrowBooksService;

    @Test
    void deleteBorrowBooksByOwnershipDeletesAllMatches() {
        Ownership ownership = mock(Ownership.class);
        when(ownership.getId()).thenReturn(5);
        List<BorrowBooks> matches = List.of(mock(BorrowBooks.class), mock(BorrowBooks.class));
        when(borrowBooksRepository.findBorrowBooksByOwnership_Id(5)).thenReturn(matches);

        borrowBooksService.deleteBorrowBooksByOwnership(ownership);

        verify(borrowBooksRepository).deleteAll(matches);
    }

    @Test
    void deleteBorrowBooksByOwnershipDoesNothingWithoutMatches() {
        Ownership ownership = mock(Ownership.class);
        when(ownership.getId()).thenReturn(5);
        when(borrowBooksRepository.findBorrowBooksByOwnership_Id(5)).thenReturn(List.of());

        borrowBooksService.deleteBorrowBooksByOwnership(ownership);

        verify(borrowBooksRepository, never()).deleteAll(any());
    }

    @Test
    void deleteBorrowBooksByOwnershipThrowsWhenOwnershipIsNull() {
        assertThatThrownBy(() -> borrowBooksService.deleteBorrowBooksByOwnership(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(borrowBooksRepository);
    }

    @Test
    void isBookPresentReturnsTrueWhenRecordExists() {
        Ownership ownership = mock(Ownership.class);
        User user = mock(User.class);
        when(borrowBooksRepository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user))
                .thenReturn(Optional.of(mock(BorrowBooks.class)));

        assertThat(borrowBooksService.isBookPresent(ownership, user)).isTrue();
    }

    @Test
    void isBookPresentReturnsFalseWhenNoRecordExists() {
        Ownership ownership = mock(Ownership.class);
        User user = mock(User.class);
        when(borrowBooksRepository.findBorrowBooksByOwnershipAndToBorrowUser(ownership, user))
                .thenReturn(Optional.empty());

        assertThat(borrowBooksService.isBookPresent(ownership, user)).isFalse();
    }

    @Test
    void saveBorrowRequestSavesRecordWithRequestStatus() {
        Ownership ownership = mock(Ownership.class);
        User user = mock(User.class);

        borrowBooksService.saveBorrowRequest(ownership, user);

        ArgumentCaptor<BorrowBooks> captor = ArgumentCaptor.forClass(BorrowBooks.class);
        verify(borrowBooksRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnership()).isSameAs(ownership);
        assertThat(captor.getValue().getToBorrowUser()).isSameAs(user);
        assertThat(captor.getValue().getBorrowSituation()).isEqualTo(BorrowSituation.BORROW_REQUEST);
    }
}
