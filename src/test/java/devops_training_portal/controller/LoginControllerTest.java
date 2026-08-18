package devops_training_portal.controller;

import devops_training_portal.entity.User;
import devops_training_portal.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import devops_training_portal.config.SecurityConfig;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller-layer tests for LoginController.
 * @WebMvcTest loads only the web layer (no real database) and UserService is mocked.
 */
@WebMvcTest(LoginController.class)
@Import(SecurityConfig.class)
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getLoginPage_returnsLoginView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void postLogin_withValidCredentials_returnsDashboard() throws Exception {
        User user = new User();
        user.setEmail("pawan@test.com");
        user.setPassword("password123");

        when(userService.loginUser("pawan@test.com", "password123")).thenReturn(user);

        mockMvc.perform(post("/login")
                        .param("email", "pawan@test.com")
                        .param("password", "password123"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void postLogin_withInvalidCredentials_returnsLoginWithError() throws Exception {
        when(userService.loginUser("wrong@test.com", "wrongpass")).thenReturn(null);

        mockMvc.perform(post("/login")
                        .param("email", "wrong@test.com")
                        .param("password", "wrongpass"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"));
    }
}
