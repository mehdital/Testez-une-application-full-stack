package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.models.User;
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

import java.time.LocalDateTime;
import java.util.Date;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SessionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        sessionRepository.deleteAll();
        teacherRepository.deleteAll();
        userRepository.deleteAll();
    }
    
    @AfterEach
    public void tearDown() {
        sessionRepository.deleteAll();
        teacherRepository.deleteAll();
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

    private User createAdmin() {
        User user = new User("admin@test.com", "Admin", "Admin", passwordEncoder.encode("password123"), true);
        return userRepository.save(user);
    }

    private User createSimpleUser() {
        User user = new User("user@test.com", "User", "User", passwordEncoder.encode("password123"), false);
        return userRepository.save(user);
    }
    
    private Teacher createTeacher() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Teacher");
        teacher.setLastName("One");
        return teacherRepository.save(teacher);
    }

    @Test
    public void shouldReturnAllSessions() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        
        Teacher teacher = createTeacher();
        
        Session session = new Session();
        session.setName("Yoga Session");
        session.setDate(new Date());
        session.setDescription("Description");
        session.setTeacher(teacher);
        sessionRepository.save(session);

        mockMvc.perform(get("/api/session")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Yoga Session"));
    }

    @Test
    public void shouldCreateSession() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        Teacher teacher = createTeacher();

        SessionDto sessionDto = new SessionDto();
        sessionDto.setName("New Session");
        sessionDto.setDate(new Date());
        sessionDto.setTeacher_id(teacher.getId());
        sessionDto.setDescription("New Description");

        mockMvc.perform(post("/api/session")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Session"));
    }
    
    @Test
    public void shouldReturnSessionById() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        Teacher teacher = createTeacher();
        
        Session session = new Session();
        session.setName("My Session");
        session.setDate(new Date());
        session.setDescription("Desc");
        session.setTeacher(teacher);
        session = sessionRepository.save(session);

        mockMvc.perform(get("/api/session/{id}", session.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("My Session"));
    }
    
    @Test
    public void shouldUpdateSession() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        Teacher teacher = createTeacher();
        
        Session session = new Session();
        session.setName("Old Name");
        session.setDate(new Date());
        session.setDescription("Desc");
        session.setTeacher(teacher);
        session = sessionRepository.save(session);

        SessionDto sessionDto = new SessionDto();
        sessionDto.setName("New Name");
        sessionDto.setDate(new Date());
        sessionDto.setTeacher_id(teacher.getId());
        sessionDto.setDescription("New Desc");

        mockMvc.perform(put("/api/session/{id}", session.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sessionDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
    }
    
    @Test
    public void shouldDeleteSession() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        Teacher teacher = createTeacher();
        
        Session session = new Session();
        session.setName("To Delete");
        session.setDate(new Date());
        session.setDescription("Desc");
        session.setTeacher(teacher);
        session = sessionRepository.save(session);

        mockMvc.perform(delete("/api/session/{id}", session.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/session/{id}", session.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldParticipateAndUnParticipate() throws Exception {
        User user = createSimpleUser();
        String token = authenticateAndGetToken("user@test.com", "password123");
        Teacher teacher = createTeacher();
        
        Session session = new Session();
        session.setName("Participation Session");
        session.setDate(new Date());
        session.setDescription("Desc");
        session.setTeacher(teacher);
        session = sessionRepository.save(session);

        // Participate
        mockMvc.perform(post("/api/session/{id}/participate/{userId}", session.getId(), user.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // UnParticipate
        mockMvc.perform(delete("/api/session/{id}/participate/{userId}", session.getId(), user.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
    
    @Test
    public void shouldReturnNotFoundForUnknownSession() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");

        mockMvc.perform(get("/api/session/{id}", 9999L)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
    
    @Test
    public void shouldReturnBadRequestForInvalidId() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");

        mockMvc.perform(get("/api/session/{id}", "invalid")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}
