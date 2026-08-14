package com.education.keycloak.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_keycloak_id", nullable = false)
    private String studentKeycloakId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private Double score;

    @Column(name = "teacher_keycloak_id", nullable = false)
    private String teacherKeycloakId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Grade() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentKeycloakId() { return studentKeycloakId; }
    public void setStudentKeycloakId(String studentKeycloakId) { this.studentKeycloakId = studentKeycloakId; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public String getTeacherKeycloakId() { return teacherKeycloakId; }
    public void setTeacherKeycloakId(String teacherKeycloakId) { this.teacherKeycloakId = teacherKeycloakId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
