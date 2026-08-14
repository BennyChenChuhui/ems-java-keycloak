package com.education.keycloak.service;

import com.education.keycloak.model.Subject;
import com.education.keycloak.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学科不存在: " + id));
    }

    public Subject createSubject(String name, String description) {
        if (subjectRepository.existsByName(name)) {
            throw new RuntimeException("学科 '" + name + "' 已存在");
        }
        return subjectRepository.save(new Subject(name, description));
    }
}
