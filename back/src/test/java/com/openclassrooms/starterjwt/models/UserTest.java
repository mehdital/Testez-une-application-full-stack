package com.openclassrooms.starterjwt.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void builder_setsRequiredFields() {
        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .id(1L)
                .email("test@test.com")
                .firstName("First")
                .lastName("Last")
                .password("pass")
                .admin(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        assertThat(user.getEmail()).isEqualTo("test@test.com");
        assertThat(user.getFirstName()).isEqualTo("First");
        assertThat(user.getLastName()).isEqualTo("Last");
        assertThat(user.isAdmin()).isTrue();
    }

    @Test
    void builder_requiresMandatoryFields() {
        assertThatThrownBy(() -> User.builder()
                .id(1L)
                .firstName("First")
                .lastName("Last")
                .password("pass")
                .admin(true)
                .build())
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> User.builder()
                .id(1L)
                .email("test@test.com")
                .lastName("Last")
                .password("pass")
                .admin(true)
                .build())
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> User.builder()
                .id(1L)
                .email("test@test.com")
                .firstName("First")
                .password("pass")
                .admin(true)
                .build())
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> User.builder()
                .id(1L)
                .email("test@test.com")
                .firstName("First")
                .lastName("Last")
                .admin(true)
                .build())
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void equals_comparesByIdAndHandlesNulls() {
        User sameRef = new User();
        assertThat(sameRef).isEqualTo(sameRef);

        User nullId1 = new User();
        User nullId2 = new User();
        assertThat(nullId1).isEqualTo(nullId2);

        User user1 = new User();
        user1.setId(1L);
        User user2 = new User();
        user2.setId(1L);
        User user3 = new User();
        user3.setId(2L);

        assertThat(user1).isEqualTo(user2);
        assertThat(user1).isNotEqualTo(user3);
        assertThat(user1).isNotEqualTo(null);
        assertThat(user1).isNotEqualTo("not-a-user");
        assertThat(user1).isNotEqualTo(nullId1);
        assertThat(nullId1).isNotEqualTo(user1);

        assertThat(nullId1.hashCode()).isEqualTo(nullId2.hashCode());
        assertThat(user1.hashCode()).isEqualTo(user2.hashCode());
    }

    @Test
    void setters_rejectNullValues() {
        User user = new User();

        user.setEmail("test@test.com");
        assertThatThrownBy(() -> user.setEmail(null)).isInstanceOf(NullPointerException.class);

        user.setFirstName("First");
        assertThatThrownBy(() -> user.setFirstName(null)).isInstanceOf(NullPointerException.class);

        user.setLastName("Last");
        assertThatThrownBy(() -> user.setLastName(null)).isInstanceOf(NullPointerException.class);

        user.setPassword("pass");
        assertThatThrownBy(() -> user.setPassword(null)).isInstanceOf(NullPointerException.class);
    }
}
