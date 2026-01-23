package com.openclassrooms.starterjwt.models;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TeacherTest {

    @Test
    void builder_setsFields() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("Ada")
                .lastName("Lovelace")
                .build();

        assertThat(teacher.getId()).isEqualTo(1L);
        assertThat(teacher.getFirstName()).isEqualTo("Ada");
        assertThat(teacher.getLastName()).isEqualTo("Lovelace");
    }

    @Test
    void equals_comparesByIdAndHandlesNulls() {
        Teacher sameRef = new Teacher();
        assertThat(sameRef).isEqualTo(sameRef);

        Teacher nullId1 = new Teacher();
        Teacher nullId2 = new Teacher();
        assertThat(nullId1).isEqualTo(nullId2);

        Teacher teacher1 = new Teacher();
        teacher1.setId(1L);
        Teacher teacher2 = new Teacher();
        teacher2.setId(1L);
        Teacher teacher3 = new Teacher();
        teacher3.setId(2L);

        assertThat(teacher1).isEqualTo(teacher2);
        assertThat(teacher1).isNotEqualTo(teacher3);
        assertThat(teacher1).isNotEqualTo(null);
        assertThat(teacher1).isNotEqualTo("not-a-teacher");
        assertThat(teacher1).isNotEqualTo(nullId1);
        assertThat(nullId1).isNotEqualTo(teacher1);

        assertThat(nullId1.hashCode()).isEqualTo(nullId2.hashCode());
        assertThat(teacher1.hashCode()).isEqualTo(teacher2.hashCode());
    }
}
