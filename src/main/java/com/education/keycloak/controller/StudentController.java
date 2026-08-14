package com.education.keycloak.controller;

import com.education.keycloak.model.Grade;
import com.education.keycloak.service.GradeService;
import com.education.keycloak.service.KeycloakAdminService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final GradeService gradeService;
    private final KeycloakAdminService keycloakAdminService;

    public StudentController(GradeService gradeService, KeycloakAdminService keycloakAdminService) {
        this.gradeService = gradeService;
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
        model.addAttribute("username", oidcUser.getPreferredUsername());
        model.addAttribute("fullName", oidcUser.getFullName());
        model.addAttribute("email", oidcUser.getEmail());

        String studentId = oidcUser.getSubject();
        List<Grade> grades = gradeService.getGradesByStudentId(studentId);

        Map<String, String> teacherNames = new HashMap<>();
        grades.forEach(g -> {
            if (!teacherNames.containsKey(g.getTeacherKeycloakId())) {
                try {
                    teacherNames.put(g.getTeacherKeycloakId(),
                            keycloakAdminService.getUserById(g.getTeacherKeycloakId()).getUsername());
                } catch (Exception e) {
                    teacherNames.put(g.getTeacherKeycloakId(), g.getTeacherKeycloakId());
                }
            }
        });

        model.addAttribute("grades", grades);
        model.addAttribute("teacherNames", teacherNames);
        return "student/dashboard";
    }
}
