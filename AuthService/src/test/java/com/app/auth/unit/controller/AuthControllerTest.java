package com.app.auth.unit.controller;

import com.app.auth.controller.AuthController;
import com.app.auth.dto.request.AuthRequest;
import com.app.auth.entities.ROLE;
import com.app.auth.entities.User;
import com.app.auth.jwt.JwtAuthFilter;
import com.app.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @MockitoBean
    private  AuthService authService;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private MockMvc mockMvc;

    ObjectMapper objectMapper;
    User user;
    AuthRequest authRequest;
    @BeforeEach
    void setUp(){
       user = new User();
        objectMapper = new ObjectMapper();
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

     when(authService.register(any(User.class))).thenReturn(user);
     mockMvc.perform(MockMvcRequestBuilders.post("/auth/register").content(objectMapper.writeValueAsBytes(user)).
             contentType(MediaType.APPLICATION_JSON))
             .andExpect(status().isCreated())
             .andExpect(jsonPath("$.name").value("test-user"));
    }

        @Test
        void testLogin() throws Exception{
            when(authService.login(any(AuthRequest.class))).thenReturn("jwt token");
            mockMvc.perform(MockMvcRequestBuilders.post("/auth/login").content(objectMapper.writeValueAsString(authRequest))
                    .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isOk()).andExpect(content().string("jwt token"));
        }
}
