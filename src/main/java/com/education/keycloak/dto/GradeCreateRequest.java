package com.education.keycloak.dto;

public class GradeCreateRequest {

    private String studentKeycloakId;
    private Long subjectId;
    private Double score;

    public String getStudentKeycloakId() { return studentKeycloakId; }
    public void setStudentKeycloakId(String studentKeycloakId) { this.studentKeycloakId = studentKeycloakId; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}
