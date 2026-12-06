package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.models.enums.RelationshipType;
import com.boekenclub.boekenclub.models.enums.Role;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import com.boekenclub.boekenclub.services.UserRelationshipService;
import com.boekenclub.boekenclub.services.UserService;
import java.util.List;
import java.util.Optional;
import com.boekenclub.boekenclub.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserRelationshipController.class)
@ContextConfiguration(classes = {UserRelationshipController.class, SecurityConfiguration.class, TestSecurityBeans.class})
@WithMockUser
class UserRelationshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String EMAIL = "piet@example.com";

    @MockitoBean
    private UserRelationshipService userRelationshipService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRelationshipRepository userRelationshipRepository;

    // POST and PUT endpoints return an HttpStatus object: the real response status
    // is always 200 and the enum name is sent as the JSON body.

    private User currentUser() {
        User user = userWithId(1);
        when(userService.getUser()).thenReturn(user);
        return user;
    }

    private User userWithId(int id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }

    private org.springframework.test.web.servlet.ResultActions requestFriend() throws Exception {
        return mockMvc.perform(post("/api/add-new-friends")
                .contentType(MediaType.TEXT_PLAIN).content(EMAIL));
    }

    @Test
    void addFriendRequestSavesRequestedRelationship() throws Exception {
        User asker = currentUser();
        User receiver = userWithId(2);
        when(userService.getUserByEmail(EMAIL)).thenReturn(receiver);
        when(userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(1, 2))
                .thenReturn(Optional.empty());

        requestFriend().andExpect(status().isOk()).andExpect(content().json("\"CREATED\""));

        ArgumentCaptor<UserRelationship> captor = ArgumentCaptor.forClass(UserRelationship.class);
        verify(userRelationshipService).saveUserRelationship(captor.capture());
        assertThat(captor.getValue().getUserOne()).isSameAs(asker);
        assertThat(captor.getValue().getUserTwo()).isSameAs(receiver);
        assertThat(captor.getValue().getRelationshipType()).isEqualTo(RelationshipType.REQUESTED);
    }

    @Test
    void addFriendRequestRejectsExistingRelationship() throws Exception {
        currentUser();
        User receiver = userWithId(2);
        when(userService.getUserByEmail(EMAIL)).thenReturn(receiver);
        when(userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(1, 2))
                .thenReturn(Optional.of(new UserRelationship()));

        requestFriend().andExpect(content().json("\"BAD_REQUEST\""));

        verify(userRelationshipService, never()).saveUserRelationship(any());
    }

    @Test
    void addFriendRequestRejectsRequestToSelf() throws Exception {
        User asker = currentUser();
        when(userService.getUserByEmail(EMAIL)).thenReturn(asker);
        when(userRelationshipRepository.findUserRelationshipByUserOneAndUserTwo(1, 1))
                .thenReturn(Optional.empty());

        requestFriend().andExpect(content().json("\"BAD_REQUEST\""));

        verify(userRelationshipService, never()).saveUserRelationship(any());
    }

    @Test
    void addFriendRequestReportsUnknownEmail() throws Exception {
        currentUser();
        when(userService.getUserByEmail(EMAIL)).thenThrow(new UsernameNotFoundException("User not found"));

        requestFriend().andExpect(status().isOk()).andExpect(content().json("\"NOT_FOUND\""));

        verify(userRelationshipService, never()).saveUserRelationship(any());
    }

    @Test
    void acceptFriendsChangesRequestToFriends() throws Exception {
        currentUser();
        UserRelationship relationship = new UserRelationship();
        relationship.setRelationshipType(RelationshipType.REQUESTED);
        when(userRelationshipRepository.findRequestedUserRelationshipByUserOneAndUserTwo(2, 1))
                .thenReturn(Optional.of(relationship));

        mockMvc.perform(put("/api/update-friends").contentType(MediaType.APPLICATION_JSON).content("2"))
                .andExpect(status().isOk())
                .andExpect(content().json("\"ACCEPTED\""));

        assertThat(relationship.getRelationshipType()).isEqualTo(RelationshipType.FRIENDS);
        verify(userRelationshipService).saveUserRelationship(relationship);
    }

    @Test
    void acceptFriendsRejectsMissingRequest() throws Exception {
        currentUser();
        when(userRelationshipRepository.findRequestedUserRelationshipByUserOneAndUserTwo(2, 1))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/update-friends").contentType(MediaType.APPLICATION_JSON).content("2"))
                .andExpect(content().json("\"BAD_REQUEST\""));

        verify(userRelationshipService, never()).saveUserRelationship(any());
    }

    @Test
    void findAllFriendNamesReturnsNames() throws Exception {
        currentUser();
        when(userRelationshipRepository.findAllFriendsUsernamesFromUserId(1))
                .thenReturn(List.of("Piet", "Klaas"));

        mockMvc.perform(get("/api/friends"))
                .andExpect(status().isOk())
                .andExpect(content().json("[\"Piet\", \"Klaas\"]", JsonCompareMode.STRICT));
    }

    @Test
    void findAllFriendRequestsReturnsUsers() throws Exception {
        currentUser();
        User asker = new User("Piet", "Pietersen", EMAIL, "encoded-password", Role.USER);
        when(userRelationshipRepository.findAllRequestUsersFromUserId(1)).thenReturn(List.of(asker));

        mockMvc.perform(get("/api/friend-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstname").value("Piet"));
    }

    @Test
    @WithAnonymousUser
    void endpointsRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/friends").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/add-new-friends").contentType(MediaType.TEXT_PLAIN).content(EMAIL))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/update-friends").contentType(MediaType.APPLICATION_JSON).content("2"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/friends")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/friend-requests")).andExpect(status().isForbidden());

        verifyNoInteractions(userRelationshipService, userService, userRelationshipRepository);
    }
}
