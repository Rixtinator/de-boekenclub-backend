package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.UserRelationship;
import com.boekenclub.boekenclub.repositories.UserRelationshipRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRelationshipServiceTest {

    @Mock
    private UserRelationshipRepository userRelationshipRepository;

    @InjectMocks
    private UserRelationshipService userRelationshipService;

    @Test
    void findFriendsOfUserReturnsRepositoryResult() {
        List<User> friends = List.of(mock(User.class));
        when(userRelationshipRepository.findAllFriends(1)).thenReturn(friends);

        assertThat(userRelationshipService.findFriendsOfUser(1)).isSameAs(friends);
    }

    @Test
    void saveUserRelationshipSavesRelationship() {
        UserRelationship relationship = mock(UserRelationship.class);

        userRelationshipService.saveUserRelationship(relationship);

        verify(userRelationshipRepository).save(relationship);
    }
}
