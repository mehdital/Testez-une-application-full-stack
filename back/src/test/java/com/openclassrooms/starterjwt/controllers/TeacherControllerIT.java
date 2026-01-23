package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TeacherControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        teacherRepository.deleteAll();
        userRepository.deleteAll();
    }
    
    @AfterEach
    public void tearDown() {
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

    private void createAdmin() {
        User user = new User("admin@test.com", "Admin", "Admin", passwordEncoder.encode("password123"), true);
        userRepository.save(user);
    }

    @Test
    public void shouldReturnAllTeachers() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        
        Teacher teacher1 = new Teacher();
        teacher1.setFirstName("Margot");
        teacher1.setLastName("Robbie");
        teacherRepository.save(teacher1);
        
        Teacher teacher2 = new Teacher();
        teacher2.setFirstName("Jennifer");
        teacher2.setLastName("Aniston");
        teacherRepository.save(teacher2);

        mockMvc.perform(get("/api/teacher")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    public void shouldReturnTeacherById() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");
        
        Teacher teacher = new Teacher();
        teacher.setFirstName("Margot");
        teacher.setLastName("Robbie");
        teacher = teacherRepository.save(teacher);

        mockMvc.perform(get("/api/teacher/{id}", teacher.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Margot"));
    }
    
    @Test
    public void shouldReturnNotFound() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");

        mockMvc.perform(get("/api/teacher/{id}", 9999L)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
    
    @Test
    public void shouldReturnBadRequest() throws Exception {
        createAdmin();
        String token = authenticateAndGetToken("admin@test.com", "password123");

        mockMvc.perform(get("/api/teacher/{id}", "invalid")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}
