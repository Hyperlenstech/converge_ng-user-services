package com.convergeNG.user_service;

import com.convergeNG.user_service.controllers.AuthController;
import com.convergeNG.user_service.controllers.ForgetPasswordController;
import com.convergeNG.user_service.controllers.UserController;
import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;
import com.convergeNG.user_service.dto.ResponseDTO.UserResponse;
import com.convergeNG.user_service.services.AuthService;
import com.convergeNG.user_service.services.ForgetPasswordService;
import com.convergeNG.user_service.services.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest({AuthController.class, ForgetPasswordController.class, UserController.class})
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
public class ValidationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private ForgetPasswordService forgetPasswordService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void signUpBlankEmailReturns400() throws Exception {
        String payload = "{\n" +
                "  \"username\": \"jdoe\",\n" +
                "  \"first_name\": \"John\",\n" +
                "  \"last_name\": \"Doe\",\n" +
                "  \"email\": \"\",\n" +
                "  \"password\": \"password123\",\n" +
                "  \"phone_number\": \"08012345678\"\n" +
                "}";

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void signUpMalformedEmailReturns400() throws Exception {
        String payload = "{\n" +
                "  \"username\": \"jdoe\",\n" +
                "  \"first_name\": \"John\",\n" +
                "  \"last_name\": \"Doe\",\n" +
                "  \"email\": \"not-an-email\",\n" +
                "  \"password\": \"password123\",\n" +
                "  \"phone_number\": \"08012345678\"\n" +
                "}";

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void signInMissingPasswordReturns400() throws Exception {
        String payload = "{\n" +
                "  \"usernameOrEmail\": \"jdoe@example.com\"\n" +
                "}";

        mockMvc.perform(post("/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("password")));
    }

    @Test
    void forgetPasswordBlankEmailReturns400() throws Exception {
        String payload = "{\n" +
                "  \"email\": \"\"\n" +
                "}";

        mockMvc.perform(post("/auth/password/forget")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void signUpValidReachesService() throws Exception {
        String payload = "{\n" +
                "  \"username\": \"jdoe\",\n" +
                "  \"first_name\": \"John\",\n" +
                "  \"last_name\": \"Doe\",\n" +
                "  \"email\": \"jdoe@example.com\",\n" +
                "  \"password\": \"password123\",\n" +
                "  \"phone_number\": \"08012345678\"\n" +
                "}";

        GenericResponse<UserResponse> resp = GenericResponse.<UserResponse>builder()
                .success(true)
                .message("ok")
                .status(200)
                .timestamp(Instant.now())
                .data(null)
                .build();

        when(authService.signUp(any())).thenReturn(resp);

        mockMvc.perform(post("/auth/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        verify(authService).signUp(any());
    }

    @Test
    void updateUserValidReachesService() throws Exception {
        String payload = "{\n" +
                "  \"email\": \"jdoe@example.com\",\n" +
                "  \"username\": \"jdoe\",\n" +
                "  \"first_name\": \"John\",\n" +
                "  \"last_name\": \"Doe\"\n" +
                "}";

        GenericResponse<UserResponse> resp = GenericResponse.<UserResponse>builder()
                .success(true)
                .message("ok")
                .status(200)
                .timestamp(Instant.now())
                .data(null)
                .build();

        when(userService.updateUser(any())).thenReturn(resp);

        mockMvc.perform(put("/users/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        verify(userService).updateUser(any());
    }
}
