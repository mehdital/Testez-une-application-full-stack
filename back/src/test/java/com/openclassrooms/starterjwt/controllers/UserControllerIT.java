package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.repository.UserRepository;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        userRepository.deleteAll();
    }
    
    @AfterEach
    public void tearDown() {
        userRepository.deleteAll();
    }

    private String authenticateAndGetToken(String email, String password) throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(email);
        loginRequest.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    @Test
    public void shouldGetById() throws Exception {
        User user = new User("test@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        user = userRepository.save(user);

        String token = authenticateAndGetToken("test@test.com", "password123");

        mockMvc.perform(get("/api/user/{id}", user.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@test.com"))
                .andExpect(jsonPath("$.firstName").value("First"))
                .andExpect(jsonPath("$.lastName").value("Last"));
    }

    @Test
    public void shouldNotGetByIdNotFound() throws Exception {
        User user = new User("test@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        userRepository.save(user);
        String token = authenticateAndGetToken("test@test.com", "password123");

        mockMvc.perform(get("/api/user/{id}", 9999L)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
    
    @Test
    public void shouldNotGetByIdBadRequest() throws Exception {
        User user = new User("test@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        userRepository.save(user);
        String token = authenticateAndGetToken("test@test.com", "password123");

        mockMvc.perform(get("/api/user/{id}", "invalid")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void shouldDeleteSelf() throws Exception {
        User user = new User("test@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        user = userRepository.save(user);

        User otherUser = new User("other@test.com", "Other", "Other", passwordEncoder.encode("password123"), false);
        userRepository.save(otherUser);

        String token = authenticateAndGetToken("test@test.com", "password123");
        String otherToken = authenticateAndGetToken("other@test.com", "password123");

        mockMvc.perform(delete("/api/user/{id}", user.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/user/{id}", user.getId())
                .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotDeleteOthers() throws Exception {
        User user1 = new User("user1@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        user1 = userRepository.save(user1);
        
        User user2 = new User("user2@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        user2 = userRepository.save(user2);

        String token1 = authenticateAndGetToken("user1@test.com", "password123");

        mockMvc.perform(delete("/api/user/{id}", user2.getId())
                .header("Authorization", "Bearer " + token1))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    public void shouldNotDeleteNotFound() throws Exception {
        User user = new User("test@test.com", "Last", "First", passwordEncoder.encode("password123"), false);
        userRepository.save(user);
        String token = authenticateAndGetToken("test@test.com", "password123");

        mockMvc.perform(delete("/api/user/{id}", 9999L)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
