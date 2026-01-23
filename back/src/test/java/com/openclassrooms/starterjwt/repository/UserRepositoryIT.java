package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserRepositoryIT {

    @Autowired
    private UserRepository userRepository;

    @Test
    void existsByEmail_returnsTrueWhenUserExists() {
        userRepository.save(new User("john.doe@example.com", "Doe", "John", "password", false));

        assertThat(userRepository.existsByEmail("john.doe@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("missing@example.com")).isFalse();
    }

    @Test
    void findByEmail_returnsUserWhenFound() {
        userRepository.save(new User("jane.doe@example.com", "Doe", "Jane", "password", false));

        assertThat(userRepository.findByEmail("jane.doe@example.com")).isPresent();
        assertThat(userRepository.findByEmail("missing@example.com")).isNotPresent();
    }

    @Test
    void save_enforcesUniqueEmailConstraint() {
        userRepository.saveAndFlush(new User("unique@example.com", "Doe", "Jane", "password", false));

        assertThatThrownBy(() -> userRepository.saveAndFlush(new User("unique@example.com", "Doe", "John", "password", false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void delete_removesUser() {
        User user = userRepository.saveAndFlush(new User("delete-me@example.com", "Doe", "Jane", "password", false));
        assertThat(userRepository.existsById(user.getId())).isTrue();

        userRepository.deleteById(user.getId());
        assertThat(userRepository.existsById(user.getId())).isFalse();
    }
}
