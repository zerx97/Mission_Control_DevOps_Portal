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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller-layer tests for RegisterController.
 */
@WebMvcTest(RegisterController.class)
@Import(SecurityConfig.class)
class RegisterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getRegisterPage_returnsRegisterViewWithEmptyUser() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void postRegister_savesUserAndRedirectsToSuccess() throws Exception {
        when(userService.registerUser(any(User.class))).thenReturn(new User());

        mockMvc.perform(post("/register")
                        .param("fullname", "Pawan")
                        .param("email", "pawan@test.com")
                        .param("password", "password123")
                        .param("mobile", "9876543210"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/success"));

        verify(userService, times(1)).registerUser(any(User.class));
    }

    @Test
    void getSuccessPage_returnsSuccessView() throws Exception {
        mockMvc.perform(get("/success"))
                .andExpect(status().isOk())
                .andExpect(view().name("success"));
    }
}
