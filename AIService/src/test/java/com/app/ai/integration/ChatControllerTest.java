package com.app.ai.integration;

import com.app.ai.dto.ChatRequest;
import com.app.ai.jwt.JwtUserPrincipal;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;


import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ChatControllerTest {

    ChatRequest request;
    JwtUserPrincipal principal;
    String conversationId;
    Authentication auth;

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    private final String SECRET = "5367566859703373367639792F423F452848284D6251655468576D5A71347437";
    @BeforeEach
    void setUp() {
        principal = new JwtUserPrincipal(1L, "test-user-name");
        request = new ChatRequest();
        conversationId = UUID.randomUUID().toString();
        request.setConversationId(conversationId);
        request.setMessage("test message");
        auth = new UsernamePasswordAuthenticationToken(principal, null, List.of(new SimpleGrantedAuthority("ROLE_BUYER")));
    }

    // local AI model and required downstream services should be running.
    @Test
    void testChat() throws Exception {


        mockMvc.perform(MockMvcRequestBuilders.post("/ai/chat")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer "+ generateToken(principal.getUsername(),principal.getUserId(), "BUYER")
                        ).with(csrf())
                        .content(objectMapper.writeValueAsString(request)).contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").isNotEmpty())
                .andExpect(jsonPath("$.conversationId").value(conversationId));

    }


    public String generateToken(String username , long userId,  String... roles) {

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("roles", List.of(roles))
                .setExpiration(new Date(System.currentTimeMillis() + 3_600_000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

}
