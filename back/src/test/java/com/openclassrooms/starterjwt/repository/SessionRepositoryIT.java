package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SessionRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SessionRepository sessionRepository;

    @Test
    void saveAndLoad_persistsTeacherAndParticipants() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Ada");
        teacher.setLastName("Lovelace");
        teacher = entityManager.persistAndFlush(teacher);

        User user = new User("participant@example.com", "Doe", "John", "password", false);
        user = entityManager.persistAndFlush(user);

        Session session = new Session();
        session.setName("Morning Yoga");
        session.setDate(new Date());
        session.setDescription("A relaxing session.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>(Collections.singletonList(user)));

        Session saved = entityManager.persistAndFlush(session);

        Session reloaded = sessionRepository.findById(saved.getId()).orElse(null);
        assertThat(reloaded).isNotNull();
        assertThat(reloaded.getTeacher()).isNotNull();
        assertThat(reloaded.getTeacher().getId()).isEqualTo(teacher.getId());
        assertThat(reloaded.getUsers()).extracting(User::getEmail).containsExactly("participant@example.com");
    }

    @Test
    void saveAndLoad_worksWithNoParticipants() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Ada");
        teacher.setLastName("Lovelace");
        teacher = entityManager.persistAndFlush(teacher);

        Session session = new Session();
        session.setName("Solo Yoga");
        session.setDate(new Date());
        session.setDescription("A solo session.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>());

        Session saved = entityManager.persistAndFlush(session);

        Session reloaded = sessionRepository.findById(saved.getId()).orElse(null);
        assertThat(reloaded).isNotNull();
        assertThat(reloaded.getUsers()).isEmpty();
    }

    @Test
    void saveAndLoad_persistsMultipleParticipants() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Ada");
        teacher.setLastName("Lovelace");
        teacher = entityManager.persistAndFlush(teacher);

        User user1 = entityManager.persistAndFlush(new User("user1@example.com", "Doe", "Jane", "password", false));
        User user2 = entityManager.persistAndFlush(new User("user2@example.com", "Doe", "John", "password", false));

        Session session = new Session();
        session.setName("Group Yoga");
        session.setDate(new Date());
        session.setDescription("A group session.");
        session.setTeacher(teacher);
        session.setUsers(new ArrayList<>());
        session.getUsers().add(user1);
        session.getUsers().add(user2);

        Session saved = entityManager.persistAndFlush(session);

        Session reloaded = sessionRepository.findById(saved.getId()).orElse(null);
        assertThat(reloaded).isNotNull();
        assertThat(reloaded.getUsers()).extracting(User::getEmail).containsExactlyInAnyOrder("user1@example.com", "user2@example.com");
    }
}
