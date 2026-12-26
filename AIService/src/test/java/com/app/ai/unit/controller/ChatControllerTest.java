package com.app.ai.unit.controller;

import com.app.ai.controller.ChatController;
import com.app.ai.dto.ChatRequest;
import com.app.ai.jwt.JwtAuthFilter;
import com.app.ai.jwt.JwtUserPrincipal;
import com.app.ai.service.ChatService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @MockitoBean
    ChatService chatService;
    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    ChatRequest request;
    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    JwtUserPrincipal principal;
    String conversationId;
    @BeforeEach
    void setUp() throws ServletException, IOException {
        principal = new JwtUserPrincipal(1L, "test-user-name");
        request = new ChatRequest();
        conversationId =UUID.randomUUID().toString();
        request.setConversationId(conversationId);
        request.setMessage("test message");

        doAnswer(inv -> {
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());
    }

    @Test
    void testChat() throws Exception {
        when(chatService.chat(anyString(), anyString(), anyString(), anyString())).thenReturn("thanks for shopping");

        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, List.of());
        mockMvc.perform(MockMvcRequestBuilders.post("/ai/chat").header(HttpHeaders.AUTHORIZATION, "Bearer test")
                        .with(authentication(auth)).with(csrf())
                        .content(objectMapper.writeValueAsString(request)).contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("thanks for shopping"))
                .andExpect(jsonPath("$.conversationId").value(conversationId));

    }
}
