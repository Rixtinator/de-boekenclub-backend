package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.Book;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.dto.BookOwnershipDto;
import com.boekenclub.boekenclub.services.OwnershipService;
import com.boekenclub.boekenclub.services.UserService;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OwnershipController.class)
@ContextConfiguration(classes = {OwnershipController.class, SecurityConfiguration.class, TestSecurityBeans.class})
@WithMockUser
class OwnershipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private OwnershipService ownershipService;

    private User currentUser() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1);
        when(userService.getUser()).thenReturn(user);
        return user;
    }

    @Test
    void addOwnershipReturnsBook() throws Exception {
        User user = currentUser();
        Book stored = new Book();
        stored.setTitle("Dune");
        when(ownershipService.addOwnership(any(Book.class), eq(user))).thenReturn(stored);

        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Dune", "author": "Frank Herbert"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));

        verify(ownershipService).addOwnership(any(Book.class), eq(user));
    }

    @Test
    void getOwnershipsByBookIdUsesCurrentUser() throws Exception {
        currentUser();
        when(ownershipService.getOwnershipsByBookId(10, 1))
                .thenReturn(new BookOwnershipDto(List.of(), true));

        mockMvc.perform(get("/api/books/{id}/ownerships", 10))
                .andExpect(status().isOk());

        verify(ownershipService).getOwnershipsByBookId(10, 1);
    }

    @Test
    void deleteOwnershipDelegatesForCurrentUser() throws Exception {
        currentUser();

        mockMvc.perform(delete("/api/books/{id}", 10))
                .andExpect(status().isOk());

        verify(ownershipService).deleteOwnership(10, 1);
    }

    @Test
    @WithAnonymousUser
    void endpointsRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/books/{id}/ownerships", 10)).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/books/{id}", 10)).andExpect(status().isForbidden());

        verifyNoInteractions(userService, ownershipService);
    }
}
