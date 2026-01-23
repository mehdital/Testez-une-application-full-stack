package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SessionService sessionService;

    @Test
    void create_delegatesToRepository() {
        Session session = new Session();
        when(sessionRepository.save(session)).thenReturn(session);

        Session saved = sessionService.create(session);

        assertThat(saved).isSameAs(session);
        verify(sessionRepository).save(session);
    }

    @Test
    void delete_delegatesToRepository() {
        sessionService.delete(1L);
        verify(sessionRepository).deleteById(1L);
    }

    @Test
    void findAll_delegatesToRepository() {
        Session session = new Session();
        when(sessionRepository.findAll()).thenReturn(Collections.singletonList(session));

        assertThat(sessionService.findAll()).containsExactly(session);
        verify(sessionRepository).findAll();
    }

    @Test
    void getById_returnsNullWhenNotFound() {
        when(sessionRepository.findById(42L)).thenReturn(Optional.empty());
        assertThat(sessionService.getById(42L)).isNull();
    }

    @Test
    void update_setsIdAndSaves() {
        Session session = new Session();
        when(sessionRepository.save(any(Session.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Session updated = sessionService.update(10L, session);

        assertThat(updated.getId()).isEqualTo(10L);
        verify(sessionRepository).save(session);
    }

    @Test
    void participate_throwsNotFound_whenSessionMissing() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> sessionService.participate(1L, 2L))
                .isInstanceOf(NotFoundException.class);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void participate_throwsNotFound_whenUserMissing() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(new Session().setUsers(new ArrayList<>())));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.participate(1L, 2L))
                .isInstanceOf(NotFoundException.class);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void participate_throwsBadRequest_whenAlreadyParticipating() {
        User existing = new User();
        existing.setId(2L);
        Session session = new Session();
        session.setUsers(new ArrayList<>(Collections.singletonList(existing)));

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> sessionService.participate(1L, 2L))
                .isInstanceOf(BadRequestException.class);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void participate_addsUserAndSaves() {
        User user = new User();
        user.setId(2L);
        Session session = new Session();
        session.setUsers(new ArrayList<>());

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(sessionRepository.save(any(Session.class))).thenAnswer(invocation -> invocation.getArgument(0));

        sessionService.participate(1L, 2L);

        assertThat(session.getUsers()).containsExactly(user);
        verify(sessionRepository).save(session);
    }

    @Test
    void noLongerParticipate_throwsNotFound_whenSessionMissing() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.noLongerParticipate(1L, 2L))
                .isInstanceOf(NotFoundException.class);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void noLongerParticipate_throwsBadRequest_whenNotParticipating() {
        User other = new User();
        other.setId(99L);
        Session session = new Session();
        session.setUsers(new ArrayList<>(Collections.singletonList(other)));

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.noLongerParticipate(1L, 2L))
                .isInstanceOf(BadRequestException.class);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void noLongerParticipate_removesUserAndSaves() {
        User target = new User();
        target.setId(2L);
        User other = new User();
        other.setId(3L);

        Session session = new Session();
        session.setUsers(new ArrayList<>(Arrays.asList(target, other)));

        when(sessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionRepository.save(any(Session.class))).thenAnswer(invocation -> invocation.getArgument(0));

        sessionService.noLongerParticipate(1L, 2L);

        assertThat(session.getUsers()).containsExactly(other);
        ArgumentCaptor<Session> savedCaptor = ArgumentCaptor.forClass(Session.class);
        verify(sessionRepository).save(savedCaptor.capture());
        assertThat(savedCaptor.getValue().getUsers()).containsExactly(other);
    }
}

