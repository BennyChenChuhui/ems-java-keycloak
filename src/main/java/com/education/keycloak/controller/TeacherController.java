package com.education.keycloak.controller;

import com.education.keycloak.dto.GradeCreateRequest;
import com.education.keycloak.dto.KeycloakUser;
import com.education.keycloak.model.Grade;
import com.education.keycloak.service.GradeService;
import com.education.keycloak.service.KeycloakAdminService;
import com.education.keycloak.service.SubjectService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final KeycloakAdminService keycloakAdminService;
    private final SubjectService subjectService;
    private final GradeService gradeService;

    public TeacherController(KeycloakAdminService keycloakAdminService,
                             SubjectService subjectService,
                             GradeService gradeService) {
        this.keycloakAdminService = keycloakAdminService;
        this.subjectService = subjectService;
        this.gradeService = gradeService;
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            model.addAttribute("username", oidcUser.getPreferredUsername());
        }
        model.addAttribute("studentCount", keycloakAdminService.getUsersByRole("student").size());
        model.addAttribute("subjectCount", subjectService.getAllSubjects().size());
        return "teacher/dashboard";
    }

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", keycloakAdminService.getUsersByRole("student"));
        return "teacher/students";
    }

    @GetMapping("/students/{studentId}")
    public String studentDetail(@PathVariable String studentId, Model model) {
        KeycloakUser student = keycloakAdminService.getUserById(studentId);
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
        model.addAttribute("student", student);
        model.addAttribute("grades", grades);
        model.addAttribute("teacherNames", teacherNames);
        return "teacher/student-detail";
    }

    @GetMapping("/scores/create")
    public String showCreateScoreForm(@RequestParam(required = false) String studentId, Model model) {
        model.addAttribute("students", keycloakAdminService.getUsersByRole("student"));
        model.addAttribute("subjects", subjectService.getAllSubjects());
        GradeCreateRequest form = new GradeCreateRequest();
        if (studentId != null) {
            form.setStudentKeycloakId(studentId);
        }
        model.addAttribute("gradeForm", form);
        return "teacher/score-create";
    }

    @PostMapping("/scores/create")
    public String createScore(@ModelAttribute GradeCreateRequest gradeForm,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
        String teacherId = oidcUser.getSubject();
        try {
            gradeService.createGrade(
                    gradeForm.getStudentKeycloakId(),
                    gradeForm.getSubjectId(),
                    gradeForm.getScore(),
                    teacherId);
            redirectAttributes.addFlashAttribute("success", "成绩录入成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "录入失败: " + e.getMessage());
            return "redirect:/teacher/scores/create";
        }
        return "redirect:/teacher/students/" + gradeForm.getStudentKeycloakId();
    }
}
