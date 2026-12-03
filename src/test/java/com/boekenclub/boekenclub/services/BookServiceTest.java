package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void saveBookReturnsSavedBook() {
        Book input = mock(Book.class);
        Book saved = mock(Book.class);
        when(bookRepository.save(input)).thenReturn(saved);

        assertThat(bookService.saveBook(input)).isSameAs(saved);
    }

    @Test
    void getAllBooksReturnsEveryBook() {
        Book first = mock(Book.class);
        Book second = mock(Book.class);
        when(bookRepository.findAll()).thenReturn(List.of(first, second));

        assertThat(bookService.getAllBooks()).containsExactly(first, second);
    }

    @Test
    void getAllBooksReturnsEmptyListWhenThereAreNoBooks() {
        when(bookRepository.findAll()).thenReturn(List.of());

        assertThat(bookService.getAllBooks()).isEmpty();
    }

    @Test
    void getBooksByBookIdReturnsBook() {
        Book book = mock(Book.class);
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));

        assertThat(bookService.getBooksByBookId(1)).isSameAs(book);
    }

    @Test
    void getBooksByBookIdReturnsNullWhenNotFound() {
        when(bookRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(bookService.getBooksByBookId(99)).isNull();
    }

    @Test
    void findOrAddBookReturnsExistingBookWithoutSaving() {
        Book input = mock(Book.class);
        Book existing = mock(Book.class);
        when(input.getTitle()).thenReturn("Dune");
        when(input.getAuthor()).thenReturn("Frank Herbert");
        when(bookRepository.findByTitleAndAuthor("Dune", "Frank Herbert")).thenReturn(existing);

        assertThat(bookService.findOrAddBook(input)).isSameAs(existing);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void findOrAddBookSavesNewBook() {
        Book input = mock(Book.class);
        Book saved = mock(Book.class);
        when(input.getTitle()).thenReturn("Dune");
        when(input.getAuthor()).thenReturn("Frank Herbert");
        when(bookRepository.findByTitleAndAuthor("Dune", "Frank Herbert")).thenReturn(null);
        when(bookRepository.save(input)).thenReturn(saved);

        assertThat(bookService.findOrAddBook(input)).isSameAs(saved);
    }

    @Test
    void getBooksFromUserIdDelegatesToRepository() {
        List<Book> books = List.of(mock(Book.class));
        when(bookRepository.getBooksFromUserId(1)).thenReturn(books);

        assertThat(bookService.getBooksFromUserId(1)).isSameAs(books);
    }

    @Test
    void getBooksFromUserListDelegatesToRepository() {
        List<User> users = List.of(mock(User.class));
        List<Book> books = List.of(mock(Book.class));
        when(bookRepository.getBooksFromUserList(users)).thenReturn(books);

        assertThat(bookService.getBooksFromUserList(users)).isSameAs(books);
    }
}
