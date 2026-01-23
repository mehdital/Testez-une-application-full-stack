package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class SessionServiceIT {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @BeforeEach
    void setUp() {
        sessionRepository.deleteAll();
        userRepository.deleteAll();
        teacherRepository.deleteAll();
    }

    @Test
    void participate_thenNoLongerParticipate_updatesParticipants() {
        Teacher teacher = teacherRepository.save(Teacher.builder().firstName("Ada").lastName("Lovelace").build());
        User user = userRepository.save(new User("participant@example.com", "Doe", "John", "password", false));

        Session session = new Session();
        session.setName("Evening Yoga");
        session.setDate(new Date());
        session.setDescription("Stretch and relax.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>());
        session = sessionRepository.save(session);

        sessionService.participate(session.getId(), user.getId());
        Session afterParticipate = sessionRepository.findById(session.getId()).orElseThrow(IllegalStateException::new);
        assertThat(afterParticipate.getUsers()).extracting(User::getId).containsExactly(user.getId());

        sessionService.noLongerParticipate(session.getId(), user.getId());
        Session afterNoLonger = sessionRepository.findById(session.getId()).orElseThrow(IllegalStateException::new);
        assertThat(afterNoLonger.getUsers()).isEmpty();
    }

    @Test
    void participate_throwsNotFound_whenSessionMissing() {
        User user = userRepository.save(new User("participant@example.com", "Doe", "John", "password", false));

        assertThatThrownBy(() -> sessionService.participate(999L, user.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void participate_throwsBadRequest_whenAlreadyParticipating() {
        Teacher teacher = teacherRepository.save(Teacher.builder().firstName("Ada").lastName("Lovelace").build());
        User user = userRepository.save(new User("participant@example.com", "Doe", "John", "password", false));

        Session session = new Session();
        session.setName("Evening Yoga");
        session.setDate(new Date());
        session.setDescription("Stretch and relax.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>());
        session.getUsers().add(user);
        Long sessionId = sessionRepository.save(session).getId();

        assertThatThrownBy(() -> sessionService.participate(sessionId, user.getId()))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void noLongerParticipate_throwsNotFound_whenSessionMissing() {
        User user = userRepository.save(new User("participant@example.com", "Doe", "John", "password", false));

        assertThatThrownBy(() -> sessionService.noLongerParticipate(999L, user.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void noLongerParticipate_throwsBadRequest_whenNotParticipating() {
        Teacher teacher = teacherRepository.save(Teacher.builder().firstName("Ada").lastName("Lovelace").build());
        User user = userRepository.save(new User("participant@example.com", "Doe", "John", "password", false));

        Session session = new Session();
        session.setName("Evening Yoga");
        session.setDate(new Date());
        session.setDescription("Stretch and relax.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>());
        Long sessionId = sessionRepository.save(session).getId();

        assertThatThrownBy(() -> sessionService.noLongerParticipate(sessionId, user.getId()))
                .isInstanceOf(BadRequestException.class);
    }
}
