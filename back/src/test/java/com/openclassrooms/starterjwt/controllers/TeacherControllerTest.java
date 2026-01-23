package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.mapper.TeacherMapper;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.services.TeacherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TeacherControllerTest {

    @Mock
    private TeacherService teacherService;

    @Mock
    private TeacherMapper teacherMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TeacherController(teacherService, teacherMapper))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void findById_returnsBadRequest_whenIdIsNotANumber() throws Exception {
        mockMvc.perform(get("/api/teacher/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findById_returnsNotFound_whenTeacherMissing() throws Exception {
        when(teacherService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/teacher/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findById_returnsOk_whenTeacherExists() throws Exception {
        when(teacherService.findById(1L)).thenReturn(new Teacher());
        when(teacherMapper.toDto(any(Teacher.class))).thenReturn(new TeacherDto());

        mockMvc.perform(get("/api/teacher/1"))
                .andExpect(status().isOk());
    }

    @Test
    void findAll_returnsOk() throws Exception {
        when(teacherService.findAll()).thenReturn(Collections.singletonList(new Teacher()));
        when(teacherMapper.toDto(any(java.util.List.class))).thenReturn(Collections.singletonList(new TeacherDto()));

        mockMvc.perform(get("/api/teacher"))
                .andExpect(status().isOk());
    }
}

