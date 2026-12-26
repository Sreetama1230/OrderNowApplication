package com.app.ai.unit.controller;

import com.app.ai.controller.RecommendationController;
import com.app.ai.jwt.JwtAuthFilter;
import com.app.ai.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecommendationController.class)
@AutoConfigureMockMvc(addFilters = false)
public class RecommendationControllerTest {

    @MockitoBean
    RecommendationService recommendationService;

    @MockitoBean
    JwtAuthFilter jwtAuthFilter;

    @Autowired
    MockMvc mockMvc;

    @Test
    void testRecommend() throws  Exception{
        when(recommendationService.recommend("Bearer abc")).thenReturn("Hi there! have a look at below products");
        mockMvc.perform(MockMvcRequestBuilders.get("/ai/recommendation").header("Authorization" , "Bearer abc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()
                        ).andExpect(content().string("Hi there! have a look at below products"));
    }

}
