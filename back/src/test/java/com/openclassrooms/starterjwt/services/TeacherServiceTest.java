package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @InjectMocks
    private TeacherService teacherService;

    @Test
    void findAll_delegatesToRepository() {
        Teacher teacher = new Teacher();
        when(teacherRepository.findAll()).thenReturn(Collections.singletonList(teacher));

        assertThat(teacherService.findAll()).containsExactly(teacher);
        verify(teacherRepository).findAll();
    }

    @Test
    void findById_returnsNullWhenNotFound() {
        when(teacherRepository.findById(1L)).thenReturn(Optional.empty());
        assertThat(teacherService.findById(1L)).isNull();
    }

    @Test
    void findById_returnsTeacherWhenFound() {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        assertThat(teacherService.findById(1L)).isSameAs(teacher);
    }
}

