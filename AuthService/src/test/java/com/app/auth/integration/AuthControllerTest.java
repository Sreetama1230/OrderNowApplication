package com.app.auth.integration;


import com.app.auth.dto.request.AuthRequest;
import com.app.auth.entities.ROLE;
import com.app.auth.entities.User;
import com.app.auth.jwt.JwtAuthFilter;
import com.app.auth.service.AuthService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;
    User user;
    AuthRequest authRequest;

    @BeforeEach
    void setUp(){
        user = new User();
        user.setName("test-user");
        user.setRole(ROLE.BUYER);
        user.setMobileNumber("9876543785");
        user.setEmail("username@gmail.com");
        user.setPassword("password");
        user.setUsername("test-username");

        authRequest = new AuthRequest();
        authRequest.setPassword("password");
        authRequest.setUsername("test-username");

    }
    @Test
    void testRegister() throws Exception {


        mockMvc.perform(MockMvcRequestBuilders.post("/auth/register").content(objectMapper.writeValueAsBytes(user)).
                        contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("test-user"))
                .andExpect(jsonPath("$.username").value("test-username"));
    }

    @Test
    void testLogin() throws Exception{
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/register").content(objectMapper.writeValueAsBytes(user)).
                        contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login").content(objectMapper.writeValueAsString(authRequest))
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk());
    }



}
