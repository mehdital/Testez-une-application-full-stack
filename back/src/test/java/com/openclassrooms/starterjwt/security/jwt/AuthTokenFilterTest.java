package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class AuthTokenFilterTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_setsAuthentication_whenJwtIsValid() throws Exception {
        JwtUtils jwtUtils = Mockito.mock(JwtUtils.class);
        UserDetailsServiceImpl userDetailsService = Mockito.mock(UserDetailsServiceImpl.class);

        AuthTokenFilter filter = new AuthTokenFilter();
        ReflectionTestUtils.setField(filter, "jwtUtils", jwtUtils);
        ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        Mockito.when(jwtUtils.validateJwtToken("valid-token")).thenReturn(true);
        Mockito.when(jwtUtils.getUserNameFromJwtToken("valid-token")).thenReturn("user@example.com");
        UserDetailsImpl principal = UserDetailsImpl.builder()
                .id(1L)
                .username("user@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .password("password")
                .build();
        Mockito.when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(principal);

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(principal);
    }

    @Test
    void doFilter_doesNotSetAuthentication_whenAuthorizationHeaderIsMissing() throws Exception {
        JwtUtils jwtUtils = Mockito.mock(JwtUtils.class);
        UserDetailsServiceImpl userDetailsService = Mockito.mock(UserDetailsServiceImpl.class);

        AuthTokenFilter filter = new AuthTokenFilter();
        ReflectionTestUtils.setField(filter, "jwtUtils", jwtUtils);
        ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}

