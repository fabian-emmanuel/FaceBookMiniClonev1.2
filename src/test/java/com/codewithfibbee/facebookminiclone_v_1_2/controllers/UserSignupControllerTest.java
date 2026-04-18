package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.config.SecurityConfig;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(UserSignupController.class)
@Import(SecurityConfig.class)
class UserSignupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void signUp_registersAndRedirects() throws Exception {
        when(userService.getUserByEmail("new@example.com")).thenReturn(null);

        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .param("firstName", "New")
                        .param("lastName", "User")
                        .param("email", "new@example.com")
                        .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?registered"));

        verify(userService).registerUser(any(User.class));
    }

    @Test
    void signUp_rejectsInvalidInput() throws Exception {
        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .param("firstName", "")
                        .param("lastName", "User")
                        .param("email", "not-an-email")
                        .param("password", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpAndLogin"));

        verify(userService, never()).registerUser(any(User.class));
    }

    @Test
    void signUp_rejectsDuplicateEmail() throws Exception {
        User existing = new User();
        existing.setEmail("dup@example.com");
        when(userService.getUserByEmail("dup@example.com")).thenReturn(existing);

        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .param("firstName", "Dup")
                        .param("lastName", "User")
                        .param("email", "dup@example.com")
                        .param("password", "password123"))
                .andExpect(status().isOk())
                .andExpect(view().name("signUpAndLogin"));

        verify(userService, never()).registerUser(any(User.class));
    }
}
