package com.openclassrooms.starterjwt.security.services;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserDetailsImplTest {

    @Test
    void getAuthorities_returnsEmptyCollection() {
        UserDetailsImpl user = UserDetailsImpl.builder().id(1L).username("a").password("p").build();
        assertThat(user.getAuthorities()).isEmpty();
    }

    @Test
    void equals_comparesById() {
        UserDetailsImpl user1 = UserDetailsImpl.builder().id(1L).username("a").password("p").build();
        UserDetailsImpl user2 = UserDetailsImpl.builder().id(1L).username("b").password("p").build();
        UserDetailsImpl user3 = UserDetailsImpl.builder().id(2L).username("a").password("p").build();

        assertThat(user1).isEqualTo(user2);
        assertThat(user1).isNotEqualTo(user3);
        assertThat(user1).isNotEqualTo(null);
        assertThat(user1).isNotEqualTo("not-a-user");
    }
}

