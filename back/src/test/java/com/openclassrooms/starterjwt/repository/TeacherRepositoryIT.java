package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Teacher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TeacherRepositoryIT {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findAll_returnsSavedTeachers() {
        teacherRepository.saveAndFlush(Teacher.builder().firstName("Ada").lastName("Lovelace").build());
        teacherRepository.saveAndFlush(Teacher.builder().firstName("Alan").lastName("Turing").build());

        assertThat(teacherRepository.findAll()).hasSize(2);
    }

    @Test
    void findById_returnsEmptyWhenMissing() {
        assertThat(teacherRepository.findById(999L)).isNotPresent();
    }
}

