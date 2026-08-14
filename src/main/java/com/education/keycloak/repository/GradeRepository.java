package com.education.keycloak.repository;

import com.education.keycloak.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentKeycloakId(String studentKeycloakId);
    List<Grade> findByTeacherKeycloakId(String teacherKeycloakId);
}
