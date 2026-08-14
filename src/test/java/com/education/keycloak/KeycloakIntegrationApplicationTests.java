package com.education.keycloak;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class KeycloakIntegrationApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homePageShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void adminPageShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void teacherPageShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/teacher"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void studentPageShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/student"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void dashboardShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection());
    }
}
