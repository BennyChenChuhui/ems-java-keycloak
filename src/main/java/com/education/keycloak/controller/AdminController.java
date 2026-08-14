package com.education.keycloak.controller;

import com.education.keycloak.dto.KeycloakUser;
import com.education.keycloak.dto.UserCreateRequest;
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

import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final KeycloakAdminService keycloakAdminService;
    private final SubjectService subjectService;
    private final GradeService gradeService;

    public AdminController(KeycloakAdminService keycloakAdminService,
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
        model.addAttribute("teacherCount", keycloakAdminService.getUsersByRole("teacher").size());
        model.addAttribute("subjectCount", subjectService.getAllSubjects().size());
        model.addAttribute("gradeCount", gradeService.getAllGrades().size());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(defaultValue = "student") String role, Model model) {
        model.addAttribute("users", keycloakAdminService.getUsersByRole(role));
        model.addAttribute("currentRole", role);
        return "admin/users";
    }

    @GetMapping("/users/create")
    public String showCreateUserForm(Model model) {
        model.addAttribute("userForm", new UserCreateRequest());
        return "admin/user-create";
    }

    @PostMapping("/users/create")
    public String createUser(@ModelAttribute UserCreateRequest userForm,
                             RedirectAttributes redirectAttributes) {
        try {
            keycloakAdminService.createUser(userForm);
            redirectAttributes.addFlashAttribute("success",
                    "用户 '" + userForm.getUsername() + "' 创建成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "创建失败: " + e.getMessage());
            return "redirect:/admin/users/create";
        }
        return "redirect:/admin/users?role=" + userForm.getRole();
    }

    @GetMapping("/subjects")
    public String listSubjects(Model model) {
        model.addAttribute("subjects", subjectService.getAllSubjects());
        return "admin/subjects";
    }

    @PostMapping("/subjects")
    public String createSubject(@RequestParam String name,
                                @RequestParam(required = false) String description,
                                RedirectAttributes redirectAttributes) {
        try {
            subjectService.createSubject(name, description);
            redirectAttributes.addFlashAttribute("success", "学科 '" + name + "' 创建成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "创建失败: " + e.getMessage());
        }
        return "redirect:/admin/subjects";
    }

    @GetMapping("/grades")
    public String listAllGrades(Model model) {
        List<Grade> grades = gradeService.getAllGrades();
        Map<String, String> userNames = buildUserNameMap(grades);
        model.addAttribute("grades", grades);
        model.addAttribute("userNames", userNames);
        return "admin/grades";
    }

    private Map<String, String> buildUserNameMap(List<Grade> grades) {
        Set<String> userIds = new HashSet<>();
        grades.forEach(g -> {
            userIds.add(g.getStudentKeycloakId());
            userIds.add(g.getTeacherKeycloakId());
        });
        Map<String, String> userNames = new HashMap<>();
        userIds.forEach(id -> {
            try {
                KeycloakUser u = keycloakAdminService.getUserById(id);
                userNames.put(id, u.getUsername());
            } catch (Exception e) {
                userNames.put(id, id);
            }
        });
        return userNames;
    }
}
