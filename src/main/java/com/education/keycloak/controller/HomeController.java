package com.education.keycloak.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.stream.Collectors;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home() {
        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        var authorities = authentication.getAuthorities();
        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_admin"))) {
            return "redirect:/admin";
        } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_teacher"))) {
            return "redirect:/teacher";
        } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_student"))) {
            return "redirect:/student";
        }
        return "redirect:/protected";
    }

    @GetMapping("/protected")
    public String protectedPage(Authentication authentication, Model model) {
        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            model.addAttribute("username", oidcUser.getPreferredUsername());
            model.addAttribute("email", oidcUser.getEmail());
            model.addAttribute("fullName", oidcUser.getFullName());
            model.addAttribute("token", oidcUser.getIdToken().getTokenValue());
        }
        model.addAttribute("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
        return "protected";
    }
}
