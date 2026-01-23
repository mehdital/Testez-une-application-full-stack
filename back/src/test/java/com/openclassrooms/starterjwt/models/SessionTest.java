package com.openclassrooms.starterjwt.models;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class SessionTest {

    @Test
    void builder_setsFields() {
        Date date = new Date();
        Teacher teacher = new Teacher();

        Session session = Session.builder()
                .id(1L)
                .name("Morning Yoga")
                .date(date)
                .description("Desc")
                .teacher(teacher)
                .build();

        assertThat(session.getId()).isEqualTo(1L);
        assertThat(session.getName()).isEqualTo("Morning Yoga");
        assertThat(session.getDate()).isEqualTo(date);
        assertThat(session.getTeacher()).isEqualTo(teacher);
    }

    @Test
    void equals_comparesByIdAndHandlesNulls() {
        Session sameRef = new Session();
        assertThat(sameRef).isEqualTo(sameRef);

        Session nullId1 = new Session();
        Session nullId2 = new Session();
        assertThat(nullId1).isEqualTo(nullId2);

        Session session1 = new Session();
        session1.setId(1L);
        Session session2 = new Session();
        session2.setId(1L);
        Session session3 = new Session();
        session3.setId(2L);

        assertThat(session1).isEqualTo(session2);
        assertThat(session1).isNotEqualTo(session3);
        assertThat(session1).isNotEqualTo(null);
        assertThat(session1).isNotEqualTo("not-a-session");
        assertThat(session1).isNotEqualTo(nullId1);
        assertThat(nullId1).isNotEqualTo(session1);

        assertThat(nullId1.hashCode()).isEqualTo(nullId2.hashCode());
        assertThat(session1.hashCode()).isEqualTo(session2.hashCode());
    }
}
