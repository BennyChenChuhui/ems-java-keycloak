package com.education.keycloak.service;

import com.education.keycloak.model.Grade;
import com.education.keycloak.model.Subject;
import com.education.keycloak.repository.GradeRepository;
import com.education.keycloak.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;
    private final SubjectRepository subjectRepository;

    public GradeService(GradeRepository gradeRepository, SubjectRepository subjectRepository) {
        this.gradeRepository = gradeRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<Grade> getGradesByStudentId(String studentKeycloakId) {
        return gradeRepository.findByStudentKeycloakId(studentKeycloakId);
    }

    public List<Grade> getAllGrades() {
        return gradeRepository.findAll();
    }

    public Grade createGrade(String studentKeycloakId, Long subjectId, Double score, String teacherKeycloakId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("学科不存在: " + subjectId));
        Grade grade = new Grade();
        grade.setStudentKeycloakId(studentKeycloakId);
        grade.setSubject(subject);
        grade.setScore(score);
        grade.setTeacherKeycloakId(teacherKeycloakId);
        return gradeRepository.save(grade);
    }
}
