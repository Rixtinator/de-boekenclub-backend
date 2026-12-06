package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.services.BookService;
import com.boekenclub.boekenclub.services.UserRelationshipService;
import com.boekenclub.boekenclub.services.UserService;
import java.util.ArrayList;
import java.util.List;
import com.boekenclub.boekenclub.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BookController.class)
@ContextConfiguration(classes = {BookController.class, SecurityConfiguration.class, TestSecurityBeans.class})
@WithMockUser
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private BookService bookService;
    @MockitoBean
    private UserRelationshipService userRelationshipService;

    private static Book book(String title) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Frank Herbert");
        return book;
    }

    private User currentUser() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1);
        when(userService.getUser()).thenReturn(user);
        return user;
    }

    @Test
    void modifySavesBook() throws Exception {
        when(bookService.saveBook(any(Book.class))).thenReturn(book("Dune"));

        mockMvc.perform(put("/api/books").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Dune", "author": "Frank Herbert"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));

        verify(bookService).saveBook(any(Book.class));
    }

    @Test
    void findAllReturnsBooks() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of(book("Dune"), book("Emma")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Dune"));
    }

    @Test
    void getBookByBookIdReturnsBook() throws Exception {
        when(bookService.getBooksByBookId(10)).thenReturn(book("Dune"));

        mockMvc.perform(get("/api/books/{id}", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));
    }

    // Current behaviour: an unknown id gives 200 with an empty body instead of 404.
    @Test
    void getBookByBookIdReturnsEmptyOkWhenNotFound() throws Exception {
        when(bookService.getBooksByBookId(99)).thenReturn(null);

        mockMvc.perform(get("/api/books/{id}", 99))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void getBooksFromUserIdReturnsCurrentUsersBooks() throws Exception {
        currentUser();
        when(bookService.getBooksFromUserId(1)).thenReturn(List.of(book("Dune")));

        mockMvc.perform(get("/api/books/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune"));
    }

    @Test
    void getBooksFromUserAndFriendsIncludesCurrentUser() throws Exception {
        User current = currentUser();
        User friend = mock(User.class);
        when(userRelationshipService.findFriendsOfUser(1)).thenReturn(new ArrayList<>(List.of(friend)));
        when(bookService.getBooksFromUserList(List.of(friend, current))).thenReturn(List.of(book("Dune")));

        mockMvc.perform(get("/api/books/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune"));

        verify(bookService).getBooksFromUserList(List.of(friend, current));
    }

    @Test
    void getBooksFromUserAndFriendsWorksWithoutFriends() throws Exception {
        User current = currentUser();
        when(userRelationshipService.findFriendsOfUser(1)).thenReturn(new ArrayList<>());
        when(bookService.getBooksFromUserList(List.of(current))).thenReturn(List.of());

        mockMvc.perform(get("/api/books/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(bookService).getBooksFromUserList(List.of(current));
    }

    @Test
    @WithAnonymousUser
    void endpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/books")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/{id}", 10)).andExpect(status().isForbidden());
        mockMvc.perform(put("/api/books").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/user")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/users")).andExpect(status().isForbidden());

        verifyNoInteractions(bookService, userService, userRelationshipService);
    }
}
